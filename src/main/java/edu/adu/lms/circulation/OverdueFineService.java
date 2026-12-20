/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Transactional service for overdue detection, dynamic ledger reads, and idempotent fine assessment/sync (LMS-009).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OverdueFineService {

    private static final Pattern FINE_ID_PATTERN = Pattern.compile("^FINE-(\\d+)$");

    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final Clock clock;

    public OverdueFineService(LoanRepository loanRepository, FineRepository fineRepository, Clock clock) {
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.clock = clock;
    }

    public FineAssessment preview(Loan loan) {
        return FineCalculator.assess(loan, LocalDate.now(clock));
    }

    public FineAssessment preview(Loan loan, LocalDate asOfDate) {
        return FineCalculator.assess(loan, asOfDate);
    }

    @Transactional(readOnly = true)
    public List<OverdueLoanView> listOverdueActive() {
        LocalDate today = LocalDate.now(clock);
        Map<String, Fine> finesByLoanId = mapFinesByLoanId(fineRepository.findAllWithDetails());
        return buildActiveOverdueViews(today, finesByLoanId);
    }

    @Transactional(readOnly = true)
    public FineLedgerView ledger(FineStatus filter) {
        LocalDate today = LocalDate.now(clock);
        List<Fine> persistedFines = fineRepository.findAllWithDetails();
        Map<String, Fine> finesByLoanId = mapFinesByLoanId(persistedFines);
        List<OverdueLoanView> activeOverdueLoans = buildActiveOverdueViews(today, finesByLoanId);

        long unpaidCount = 0;
        long paidCount = 0;
        long waivedCount = 0;
        BigDecimal totalUnpaid = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        List<FineLedgerRow> rows = new ArrayList<>();

        for (Fine fine : persistedFines) {
            Loan loan = fine.getLoan();
            int displayDays = fine.getOverdueDays();
            BigDecimal displayAmount = fine.getAmount().setScale(2, RoundingMode.HALF_UP);
            boolean liveDrift = false;

            if (fine.getStatus() == FineStatus.UNPAID && loan.getStatus() == LoanStatus.ACTIVE) {
                FineAssessment live = FineCalculator.assess(loan, today);
                if (live.overdue()
                        && (live.overdueDays() != displayDays || live.amount().compareTo(displayAmount) != 0)) {
                    displayDays = live.overdueDays();
                    displayAmount = live.amount();
                    liveDrift = true;
                }
            }

            switch (fine.getStatus()) {
                case UNPAID -> {
                    unpaidCount++;
                    totalUnpaid = totalUnpaid.add(displayAmount);
                }
                case PAID -> paidCount++;
                case WAIVED -> waivedCount++;
            }

            if (filter == null || fine.getStatus() == filter) {
                rows.add(toLedgerRow(fine, loan, displayDays, displayAmount, liveDrift));
            }
        }

        long pendingSyncCount = 0;
        for (OverdueLoanView overdue : activeOverdueLoans) {
            if (overdue.syncNeeded()) {
                pendingSyncCount++;
            }
            if (overdue.existingFineId() == null) {
                totalUnpaid = totalUnpaid.add(overdue.accruedAmount());
            }
        }

        String activeFilter = filter == null ? "ALL" : filter.name();
        return new FineLedgerView(
                today,
                activeFilter,
                activeOverdueLoans.size(),
                unpaidCount,
                paidCount,
                waivedCount,
                persistedFines.size(),
                totalUnpaid.setScale(2, RoundingMode.HALF_UP),
                pendingSyncCount,
                activeOverdueLoans,
                rows
        );
    }

    @Transactional
    public Optional<Fine> assess(Loan loan, LocalDate asOfDate) {
        FineAssessment assessment = FineCalculator.assess(loan, asOfDate);
        if (!assessment.overdue()) {
            return Optional.empty();
        }

        Optional<Fine> existingOpt = fineRepository.findByLoanLoanId(loan.getLoanId());
        if (existingOpt.isPresent()) {
            Fine existing = existingOpt.get();
            if (existing.getStatus() != FineStatus.UNPAID) {
                return Optional.of(existing);
            }
            existing.setOverdueDays(assessment.overdueDays());
            existing.setAmount(assessment.amount());
            existing.setCurrency(FineCalculator.CURRENCY);
            existing.setAssessedOn(assessment.effectiveEndDate());
            return Optional.of(fineRepository.saveAndFlush(existing));
        }

        String nextFineId = generateNextFineId();
        Fine created = new Fine(
                nextFineId,
                loan,
                null,
                assessment.overdueDays(),
                assessment.amount(),
                FineCalculator.CURRENCY,
                FineStatus.UNPAID,
                assessment.effectiveEndDate(),
                null
        );
        return Optional.of(fineRepository.saveAndFlush(created));
    }

    @Transactional
    public FineSyncResult syncActiveOverdue() {
        LocalDate today = LocalDate.now(clock);
        List<Loan> overdueActiveLoans = loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, today);

        int created = 0;
        int updated = 0;
        int unchanged = 0;
        int skippedSettled = 0;

        for (Loan loan : overdueActiveLoans) {
            FineAssessment assessment = FineCalculator.assess(loan, today);
            if (!assessment.overdue()) {
                continue;
            }
            Optional<Fine> existingOpt = fineRepository.findByLoanLoanId(loan.getLoanId());
            if (existingOpt.isEmpty()) {
                assess(loan, today);
                created++;
                continue;
            }
            Fine existing = existingOpt.get();
            if (existing.getStatus() != FineStatus.UNPAID) {
                skippedSettled++;
                continue;
            }
            boolean differs = existing.getOverdueDays() != assessment.overdueDays()
                    || existing.getAmount().compareTo(assessment.amount()) != 0
                    || !assessment.effectiveEndDate().equals(existing.getAssessedOn());
            if (differs) {
                assess(loan, today);
                updated++;
            } else {
                unchanged++;
            }
        }

        return new FineSyncResult(created, updated, unchanged, skippedSettled);
    }

    private List<OverdueLoanView> buildActiveOverdueViews(LocalDate today, Map<String, Fine> finesByLoanId) {
        List<Loan> overdueLoans = loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, today);
        List<OverdueLoanView> views = new ArrayList<>(overdueLoans.size());
        for (Loan loan : overdueLoans) {
            FineAssessment assessment = FineCalculator.assess(loan, today);
            Fine existing = finesByLoanId.get(loan.getLoanId());
            boolean syncNeeded = existing == null
                    || (existing.getStatus() == FineStatus.UNPAID
                    && (existing.getOverdueDays() != assessment.overdueDays()
                    || existing.getAmount().compareTo(assessment.amount()) != 0
                    || !assessment.effectiveEndDate().equals(existing.getAssessedOn())));

            Member member = loan.getMember();
            BookCopy copy = loan.getBookCopy();
            Book book = copy.getBook();
            views.add(new OverdueLoanView(
                    loan.getLoanId(),
                    member.getMemberId(),
                    member.getFirstName() + " " + member.getLastName(),
                    member.getMemberType(),
                    member.getStatus(),
                    book.getTitle(),
                    formatAuthors(book),
                    copy.getBarcode(),
                    loan.getDueDate(),
                    assessment.overdueDays(),
                    assessment.amount(),
                    assessment.currency(),
                    existing == null ? null : existing.getFineId(),
                    existing == null ? null : existing.getStatus(),
                    syncNeeded
            ));
        }
        return views;
    }

    private FineLedgerRow toLedgerRow(
            Fine fine,
            Loan loan,
            int displayDays,
            BigDecimal displayAmount,
            boolean liveDrift
    ) {
        Member member = loan.getMember();
        BookCopy copy = loan.getBookCopy();
        Book book = copy.getBook();
        String settledByUsername = fine.getSettledBy() == null ? null : fine.getSettledBy().getUsername();
        return new FineLedgerRow(
                fine.getFineId(),
                loan.getLoanId(),
                loan.getStatus(),
                member.getMemberId(),
                member.getFirstName() + " " + member.getLastName(),
                member.getMemberType(),
                member.getStatus(),
                book.getTitle(),
                formatAuthors(book),
                copy.getBarcode(),
                loan.getDueDate(),
                displayDays,
                displayAmount,
                fine.getCurrency(),
                fine.getStatus(),
                fine.getAssessedOn(),
                fine.getSettledOn(),
                settledByUsername,
                liveDrift
        );
    }

    private Map<String, Fine> mapFinesByLoanId(List<Fine> fines) {
        Map<String, Fine> map = new HashMap<>(fines.size());
        for (Fine fine : fines) {
            map.put(fine.getLoan().getLoanId(), fine);
        }
        return map;
    }

    private String formatAuthors(Book book) {
        List<String> authors = book.getAuthors();
        if (authors == null || authors.isEmpty()) {
            return "Unknown Author";
        }
        return String.join(", ", authors);
    }

    private String generateNextFineId() {
        long maxNumber = 0;
        for (String existingId : fineRepository.findAllFineIds()) {
            if (existingId == null) {
                continue;
            }
            Matcher matcher = FINE_ID_PATTERN.matcher(existingId);
            if (matcher.matches()) {
                long numeric = Long.parseLong(matcher.group(1));
                if (numeric > maxNumber) {
                    maxNumber = numeric;
                }
            }
        }
        return String.format("FINE-%04d", maxNumber + 1);
    }
}
