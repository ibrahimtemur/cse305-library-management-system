/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Transactional service executing once-only loan renewal with hold expiry, reserved guard, BR-011 checks, and IDOR protection (LMS-014).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.ReservationRepository;
import edu.adu.lms.security.MemberCirculationGuard;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

@Service
public class LoanRenewalService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationExpiryService reservationExpiryService;
    private final MemberCirculationGuard memberCirculationGuard;
    private final Clock clock;

    public LoanRenewalService(
            LoanRepository loanRepository,
            BookRepository bookRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository,
            ReservationExpiryService reservationExpiryService,
            MemberCirculationGuard memberCirculationGuard,
            Clock clock
    ) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.reservationExpiryService = reservationExpiryService;
        this.memberCirculationGuard = memberCirculationGuard;
        this.clock = clock;
    }

    @Transactional
    public LoanRenewalResult renewForMember(String loanId, String actorMemberId) {
        return renewInternal(loanId, actorMemberId);
    }

    @Transactional
    public LoanRenewalResult renewForDesk(String loanId) {
        return renewInternal(loanId, null);
    }

    private LoanRenewalResult renewInternal(String loanId, String actorMemberId) {
        if (loanId == null || loanId.isBlank()) {
            throw new LoanRenewalRejectedException("LOAN_NOT_FOUND", "Loan ID must not be empty.");
        }
        String normalizedLoanId = loanId.trim();
        // Resolve scalar ISBN and acquire book lock BEFORE loading Loan so concurrent renewals serialize cleanly (REV-S3-003).
        String isbn13 = loanRepository.findBookIsbn13ByLoanId(normalizedLoanId)
                .orElseThrow(() -> new LoanRenewalRejectedException(
                        "LOAN_NOT_FOUND", "Loan '" + normalizedLoanId + "' was not found."));
        bookRepository.findByIsbn13ForUpdate(isbn13);

        // Expire stale READY holds before checking the reserved guard (BR-013 / BR-004).
        reservationExpiryService.expireOverdueHolds();

        Loan loan = loanRepository.findByLoanIdWithDetails(normalizedLoanId)
                .orElseThrow(() -> new LoanRenewalRejectedException(
                        "LOAN_NOT_FOUND", "Loan '" + normalizedLoanId + "' was not found."));

        Member member = loan.getMember();
        if (actorMemberId != null && !member.getMemberId().equalsIgnoreCase(actorMemberId.trim())) {
            throw new AccessDeniedException("Members can only renew their own loans.");
        }

        Book book = loan.getBookCopy().getBook();

        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new LoanRenewalRejectedException(
                    "LOAN_NOT_ACTIVE", "Only ACTIVE loans can be renewed.");
        }

        int currentRenewals = loan.getRenewalCount() == null ? 0 : loan.getRenewalCount();
        if (currentRenewals >= 1) {
            throw new LoanRenewalRejectedException(
                    "MAX_RENEWALS_REACHED", "This loan has already been renewed once (BR-005).");
        }

        LocalDate today = LocalDate.now(clock);
        if (today.isAfter(loan.getDueDate())) {
            throw new LoanRenewalRejectedException(
                    "LOAN_OVERDUE", "Overdue loans cannot be renewed. Return the copy at the desk (BR-004).");
        }

        if (!memberCirculationGuard.canRenew(member.getStatus())) {
            throw new LoanRenewalRejectedException(
                    "MEMBER_SUSPENDED", "Suspended members cannot renew loans (BR-011).");
        }

        if (loanRepository.existsByMemberMemberIdAndStatusAndDueDateBefore(
                member.getMemberId(), LoanStatus.ACTIVE, today)) {
            throw new LoanRenewalRejectedException(
                    "OTHER_OVERDUE_LOAN", "Resolve overdue active loan(s) before renewing (BR-011).");
        }

        BigDecimal unpaidTotal = fineRepository
                .findByLoanMemberMemberIdAndStatus(member.getMemberId(), FineStatus.UNPAID)
                .stream()
                .map(f -> f.getAmount() == null ? BigDecimal.ZERO : f.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (unpaidTotal.compareTo(BigDecimal.ZERO) > 0) {
            throw new LoanRenewalRejectedException(
                    "UNPAID_FINE", "Settle unpaid fine balance (" + unpaidTotal.toPlainString() + " TRY) before renewing (BR-011).");
        }

        if (reservationRepository.existsByBookIsbn13AndStatusIn(
                book.getIsbn13(), ReservationService.OPEN_STATUSES)) {
            throw new LoanRenewalRejectedException(
                    "BOOK_RESERVED", "Cannot renew because another member has an open reservation on this title (BR-004).");
        }

        LocalDate previousDue = loan.getDueDate();
        LocalDate newDue = loan.getCheckoutDate().plusDays(LoanPolicy.STANDARD_LOAN_DAYS * 2L);
        loan.setRenewalCount(currentRenewals + 1);
        loan.setRenewedOn(today);
        loan.setDueDate(newDue);
        loanRepository.saveAndFlush(loan);

        return new LoanRenewalResult(
                loan.getLoanId(),
                member.getMemberId(),
                book.getTitle(),
                loan.getBookCopy().getBarcode(),
                previousDue,
                newDue,
                today,
                loan.getRenewalCount()
        );
    }
}
