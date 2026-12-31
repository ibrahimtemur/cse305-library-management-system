/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Shared read-only service assembling member self-service and librarian inspection views with BR-006 cooldowns, fine sync delta, notifications, and renewal flags (LMS-013, LMS-017, LMS-014, ACT-S3-02).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.admin.MemberNotFoundException;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Notification;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.NotificationRepository;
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
    private final NotificationRepository notificationRepository;
    private final Clock clock;

    public MemberAccountService(
            MemberRepository memberRepository,
            LoanRepository loanRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository,
            NotificationRepository notificationRepository,
            Clock clock
    ) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.notificationRepository = notificationRepository;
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
        List<Notification> allNotifications = notificationRepository.findByMemberIdWithDetails(memberKey);

        Map<String, Fine> fineByLoanId = new HashMap<>();
        BigDecimal unpaidFineTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        int unpaidFineCount = 0;

        for (Fine fine : allFines) {
            fineByLoanId.put(fine.getLoan().getLoanId(), fine);
            BigDecimal amount = (fine.getAmount() == null ? BigDecimal.ZERO : fine.getAmount())
                    .setScale(2, RoundingMode.HALF_UP);
            if (fine.getStatus() == FineStatus.UNPAID) {
                unpaidFineTotal = unpaidFineTotal.add(amount);
                unpaidFineCount++;
            }
        }

        boolean suspended = member.getStatus() == MemberStatus.SUSPENDED;
        boolean hasUnpaidFine = unpaidFineTotal.compareTo(BigDecimal.ZERO) > 0;
        int overdueLoanCount = 0;
        BigDecimal pendingSyncDelta = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (Loan loan : allLoans) {
            if (loan.getStatus() == LoanStatus.ACTIVE) {
                FineAssessment assessment = FineCalculator.assess(loan, today);
                if (assessment.overdue()) {
                    overdueLoanCount++;
                    Fine persisted = fineByLoanId.get(loan.getLoanId());
                    if (persisted == null) {
                        pendingSyncDelta = pendingSyncDelta.add(assessment.amount());
                    } else if (persisted.getStatus() == FineStatus.UNPAID) {
                        BigDecimal diff = assessment.amount().subtract(persisted.getAmount());
                        if (diff.compareTo(BigDecimal.ZERO) > 0) {
                            pendingSyncDelta = pendingSyncDelta.add(diff);
                        }
                    }
                }
            }
        }

        List<MemberAccountView.ActiveLoanRow> activeLoans = new ArrayList<>();
        List<MemberAccountView.LoanHistoryRow> loanHistory = new ArrayList<>();
        Map<String, Loan> latestRenewedReturnByIsbn = new HashMap<>();

        for (Loan loan : allLoans) {
            Book book = loan.getBookCopy().getBook();
            String barcode = loan.getBookCopy().getBarcode();
            int renewalCount = loan.getRenewalCount() == null ? 0 : loan.getRenewalCount();

            if (loan.getStatus() == LoanStatus.ACTIVE) {
                FineAssessment assessment = FineCalculator.assess(loan, today);
                String blockedReason = determineRenewalBlockedReason(
                        suspended,
                        overdueLoanCount > 0,
                        hasUnpaidFine,
                        renewalCount,
                        assessment.overdue(),
                        book.getIsbn13()
                );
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
                        renewalCount,
                        blockedReason == null,
                        blockedReason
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
        for (Fine fine : allFines) {
            Loan loan = fine.getLoan();
            Book book = loan.getBookCopy().getBook();
            BigDecimal amount = (fine.getAmount() == null ? BigDecimal.ZERO : fine.getAmount())
                    .setScale(2, RoundingMode.HALF_UP);
            fines.add(new MemberAccountView.FineRow(
                    fine.getFineId(),
                    loan.getLoanId(),
                    loan.getStatus(),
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

        List<MemberAccountView.NotificationRow> notifications = allNotifications.stream()
                .map(n -> new MemberAccountView.NotificationRow(
                        n.getNotificationId(),
                        n.getReservation() == null ? null : n.getReservation().getReservationId(),
                        n.getType(),
                        n.getMessage(),
                        n.getCreatedOn(),
                        n.getReadOn(),
                        n.isUnread()
                ))
                .toList();
        int unreadCount = (int) notifications.stream().filter(MemberAccountView.NotificationRow::unread).count();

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
                pendingSyncDelta.setScale(2, RoundingMode.HALF_UP),
                activeCooldowns.size(),
                reservations.size(),
                unreadCount,
                circulationBlocks.isEmpty(),
                List.copyOf(circulationBlocks),
                List.copyOf(activeLoans),
                List.copyOf(loanHistory),
                List.copyOf(activeCooldowns),
                List.copyOf(fines),
                reservations,
                notifications
        );
    }

    private String determineRenewalBlockedReason(
            boolean suspended,
            boolean hasAnyOverdueLoan,
            boolean hasUnpaidFine,
            int renewalCount,
            boolean thisLoanOverdue,
            String isbn13
    ) {
        if (renewalCount >= 1) {
            return "Max 1 renewal used (BR-005)";
        }
        if (thisLoanOverdue) {
            return "Overdue loan (BR-004)";
        }
        if (suspended) {
            return "Account suspended (BR-011)";
        }
        if (hasAnyOverdueLoan) {
            return "Other overdue loan (BR-011)";
        }
        if (hasUnpaidFine) {
            return "Unpaid fine (BR-011)";
        }
        if (reservationRepository.existsByBookIsbn13AndStatusIn(
                isbn13, List.of(ReservationStatus.WAITING, ReservationStatus.READY))) {
            return "Reserved by queue (BR-004)";
        }
        return null;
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
