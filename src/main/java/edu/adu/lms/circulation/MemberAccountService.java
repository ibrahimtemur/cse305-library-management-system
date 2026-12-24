/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Shared read-only service assembling member self-service and librarian inspection views with BR-006 cooldowns and live FineCalculator previews (LMS-013).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.admin.MemberNotFoundException;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class MemberAccountService {

    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final Clock clock;

    public MemberAccountService(
            MemberRepository memberRepository,
            LoanRepository loanRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository,
            Clock clock
    ) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.clock = clock;
    }

    public MemberAccountView loadByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new MemberNotFoundException("null");
        }
        Member member = memberRepository.findByMemberIdIgnoreCase(memberId.trim())
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        return buildView(member);
    }

    public MemberAccountView loadById(Long id) {
        if (id == null) {
            throw new MemberNotFoundException("null");
        }
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
        return buildView(member);
    }

    private MemberAccountView buildView(Member member) {
        LocalDate today = LocalDate.now(clock);
        String memberKey = member.getMemberId();

        List<Loan> allLoans = loanRepository.findByMemberIdWithDetails(memberKey);
        List<Fine> allFines = fineRepository.findByMemberIdWithDetails(memberKey);
        List<Reservation> allReservations = reservationRepository.findByMemberIdWithDetails(memberKey);

        List<MemberAccountView.ActiveLoanRow> activeLoans = new ArrayList<>();
        List<MemberAccountView.LoanHistoryRow> loanHistory = new ArrayList<>();
        Map<String, Loan> latestRenewedReturnByIsbn = new HashMap<>();
        int overdueLoanCount = 0;

        for (Loan loan : allLoans) {
            Book book = loan.getBookCopy().getBook();
            String barcode = loan.getBookCopy().getBarcode();
            int renewalCount = loan.getRenewalCount() == null ? 0 : loan.getRenewalCount();

            if (loan.getStatus() == LoanStatus.ACTIVE) {
                FineAssessment assessment = FineCalculator.assess(loan, today);
                if (assessment.overdue()) {
                    overdueLoanCount++;
                }
                activeLoans.add(new MemberAccountView.ActiveLoanRow(
                        loan.getLoanId(),
                        book.getIsbn13(),
                        book.getTitle(),
                        barcode,
                        loan.getCheckoutDate(),
                        loan.getDueDate(),
                        assessment.overdue(),
                        assessment.overdueDays(),
                        assessment.amount(),
                        assessment.currency(),
                        renewalCount
                ));
            } else if (loan.getStatus() == LoanStatus.RETURNED || loan.getStatus() == LoanStatus.LOST) {
                LocalDate closedDate = resolveClosedDate(loan);
                loanHistory.add(new MemberAccountView.LoanHistoryRow(
                        loan.getLoanId(),
                        book.getIsbn13(),
                        book.getTitle(),
                        barcode,
                        loan.getCheckoutDate(),
                        loan.getDueDate(),
                        closedDate,
                        loan.getStatus(),
                        renewalCount
                ));

                if (loan.getStatus() == LoanStatus.RETURNED && renewalCount >= 1 && loan.getReturnDate() != null) {
                    Loan existing = latestRenewedReturnByIsbn.get(book.getIsbn13());
                    if (existing == null || loan.getReturnDate().isAfter(existing.getReturnDate())) {
                        latestRenewedReturnByIsbn.put(book.getIsbn13(), loan);
                    }
                }
            }
        }

        loanHistory.sort(Comparator
                .comparing(MemberAccountView.LoanHistoryRow::closedDate, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(MemberAccountView.LoanHistoryRow::loanId, Comparator.reverseOrder()));

        List<MemberAccountView.CooldownRow> activeCooldowns = new ArrayList<>();
        for (Loan loan : latestRenewedReturnByIsbn.values()) {
            LocalDate firstAllowed = loan.getReturnDate().plusDays(LoanPolicy.COOLDOWN_DAYS);
            if (today.isBefore(firstAllowed)) {
                int daysRemaining = Math.toIntExact(ChronoUnit.DAYS.between(today, firstAllowed));
                Book book = loan.getBookCopy().getBook();
                activeCooldowns.add(new MemberAccountView.CooldownRow(
                        book.getIsbn13(),
                        book.getTitle(),
                        loan.getBookCopy().getBarcode(),
                        loan.getReturnDate(),
                        firstAllowed,
                        daysRemaining
                ));
            }
        }
        activeCooldowns.sort(Comparator
                .comparing(MemberAccountView.CooldownRow::firstAllowedBorrowDate)
                .thenComparing(MemberAccountView.CooldownRow::bookTitle));

        List<MemberAccountView.FineRow> fines = new ArrayList<>();
        BigDecimal unpaidFineTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        int unpaidFineCount = 0;

        for (Fine fine : allFines) {
            Loan loan = fine.getLoan();
            Book book = loan.getBookCopy().getBook();
            BigDecimal amount = (fine.getAmount() == null ? BigDecimal.ZERO : fine.getAmount())
                    .setScale(2, RoundingMode.HALF_UP);
            if (fine.getStatus() == FineStatus.UNPAID) {
                unpaidFineTotal = unpaidFineTotal.add(amount);
                unpaidFineCount++;
            }
            fines.add(new MemberAccountView.FineRow(
                    fine.getFineId(),
                    loan.getLoanId(),
                    book.getTitle(),
                    loan.getBookCopy().getBarcode(),
                    fine.getOverdueDays() == null ? 0 : fine.getOverdueDays(),
                    amount,
                    fine.getCurrency() == null ? FineCalculator.CURRENCY : fine.getCurrency(),
                    fine.getStatus(),
                    fine.getAssessedOn(),
                    fine.getSettledOn(),
                    fine.getSettledBy() == null ? null : fine.getSettledBy().getUsername()
            ));
        }

        List<MemberAccountView.ReservationRow> reservations = allReservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.READY || r.getStatus() == ReservationStatus.WAITING)
                .sorted(Comparator
                        .comparingInt((Reservation r) -> r.getStatus() == ReservationStatus.READY ? 0 : 1)
                        .thenComparing(Reservation::getQueuePosition, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Reservation::getCreatedOn, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Reservation::getReservationId))
                .map(r -> new MemberAccountView.ReservationRow(
                        r.getReservationId(),
                        r.getBook().getIsbn13(),
                        r.getBook().getTitle(),
                        r.getStatus(),
                        r.getQueuePosition(),
                        r.getCreatedOn(),
                        r.getReadyCopy() == null ? null : r.getReadyCopy().getBarcode(),
                        r.getReadyOn(),
                        r.getHoldUntil()
                ))
                .toList();

        boolean suspended = member.getStatus() == MemberStatus.SUSPENDED;
        int quotaLimit = LoanPolicy.maxLoansFor(member.getMemberType());
        int activeLoanCount = activeLoans.size();

        List<String> circulationBlocks = new ArrayList<>();
        if (suspended) {
            circulationBlocks.add("Account status is SUSPENDED — borrowing, renewing, and reserving are blocked (BR-011).");
        }
        if (overdueLoanCount > 0) {
            circulationBlocks.add(overdueLoanCount + " overdue active loan(s) must be returned before borrowing again (BR-004).");
        }
        if (unpaidFineTotal.compareTo(BigDecimal.ZERO) > 0) {
            circulationBlocks.add("Unpaid fine balance of " + unpaidFineTotal.toPlainString()
                    + " " + FineCalculator.CURRENCY + " blocks new checkouts (BR-010).");
        }
        if (activeLoanCount >= quotaLimit) {
            circulationBlocks.add("Active loan quota reached (" + activeLoanCount + " / " + quotaLimit + " books, BR-002).");
        }

        return new MemberAccountView(
                member.getId(),
                memberKey,
                member.getFirstName() + " " + member.getLastName(),
                member.getEmail(),
                member.getMemberType(),
                member.getDepartment(),
                member.getRegisteredOn(),
                member.getStatus(),
                suspended,
                quotaLimit,
                activeLoanCount,
                overdueLoanCount,
                unpaidFineTotal,
                unpaidFineCount,
                activeCooldowns.size(),
                reservations.size(),
                circulationBlocks.isEmpty(),
                List.copyOf(circulationBlocks),
                List.copyOf(activeLoans),
                List.copyOf(loanHistory),
                List.copyOf(activeCooldowns),
                List.copyOf(fines),
                reservations
        );
    }

    private static LocalDate resolveClosedDate(Loan loan) {
        if (loan.getReturnDate() != null) {
            return loan.getReturnDate();
        }
        if (loan.getLostReportedOn() != null) {
            return loan.getLostReportedOn();
        }
        return loan.getCheckoutDate();
    }
}
