/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Single-source service computing fine KPI totals consistently across ledger, account, dashboard, and reports (ACT-S3-02).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class FineSummaryService {

    private final FineRepository fineRepository;
    private final LoanRepository loanRepository;
    private final Clock clock;

    public FineSummaryService(
            FineRepository fineRepository,
            LoanRepository loanRepository,
            Clock clock
    ) {
        this.fineRepository = fineRepository;
        this.loanRepository = loanRepository;
        this.clock = clock;
    }

    public FineSummaryDto summarizeAll() {
        LocalDate today = LocalDate.now(clock);
        List<Fine> fines = fineRepository.findAllWithDetails();
        List<Loan> overdueActiveLoans = loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, today);
        return summarize(today, fines, overdueActiveLoans);
    }

    public FineSummaryDto summarizeForMember(String memberId) {
        LocalDate today = LocalDate.now(clock);
        List<Fine> fines = fineRepository.findByMemberIdWithDetails(memberId);
        List<Loan> overdueActiveLoans = loanRepository.findByMemberIdWithDetails(memberId).stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE && l.getDueDate().isBefore(today))
                .toList();
        return summarize(today, fines, overdueActiveLoans);
    }

    public FineSummaryDto summarize(LocalDate today, List<Fine> fines, List<Loan> overdueActiveLoans) {
        long unpaidCount = 0;
        long paidCount = 0;
        long waivedCount = 0;
        BigDecimal persistedUnpaid = zero();
        Map<String, Fine> fineByLoanId = new HashMap<>(fines.size());

        for (Fine fine : fines) {
            if (fine.getLoan() != null && fine.getLoan().getLoanId() != null) {
                fineByLoanId.put(fine.getLoan().getLoanId(), fine);
            }
            BigDecimal amount = scale(fine.getAmount());
            switch (fine.getStatus()) {
                case UNPAID -> {
                    unpaidCount++;
                    persistedUnpaid = persistedUnpaid.add(amount);
                }
                case PAID -> paidCount++;
                case WAIVED -> waivedCount++;
            }
        }

        BigDecimal pendingSyncDelta = zero();
        long pendingSyncCount = 0;
        for (Loan loan : overdueActiveLoans) {
            if (loan.getStatus() != LoanStatus.ACTIVE) {
                continue;
            }
            FineAssessment live = FineCalculator.assess(loan, today);
            if (!live.overdue()) {
                continue;
            }
            Fine existing = fineByLoanId.get(loan.getLoanId());
            if (existing == null) {
                pendingSyncCount++;
                pendingSyncDelta = pendingSyncDelta.add(live.amount());
            } else if (existing.getStatus() == FineStatus.UNPAID) {
                BigDecimal persistedAmount = scale(existing.getAmount());
                boolean syncNeeded = existing.getOverdueDays() != live.overdueDays()
                        || persistedAmount.compareTo(live.amount()) != 0
                        || !live.effectiveEndDate().equals(existing.getAssessedOn());
                if (syncNeeded) {
                    pendingSyncCount++;
                }
                BigDecimal diff = live.amount().subtract(persistedAmount);
                if (diff.compareTo(BigDecimal.ZERO) > 0) {
                    pendingSyncDelta = pendingSyncDelta.add(diff);
                }
            }
        }

        persistedUnpaid = scale(persistedUnpaid);
        pendingSyncDelta = scale(pendingSyncDelta);
        BigDecimal totalLiveUnpaid = scale(persistedUnpaid.add(pendingSyncDelta));

        return new FineSummaryDto(
                today,
                overdueActiveLoans.size(),
                unpaidCount,
                paidCount,
                waivedCount,
                fines.size(),
                persistedUnpaid,
                pendingSyncDelta,
                totalLiveUnpaid,
                pendingSyncCount
        );
    }

    private static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal scale(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
