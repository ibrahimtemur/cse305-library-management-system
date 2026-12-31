/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Transactional application service enforcing LMS-007/LMS-017 checkout eligibility, cooldown, referenceOnly, READY hold pickup, and atomic loan creation.
 */
package edu.adu.lms.circulation;

import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import edu.adu.lms.security.MemberCirculationGuard;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class CheckoutService {

    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final MemberCirculationGuard memberCirculationGuard;
    private final CopyLifecycleService copyLifecycleService;
    private final ReservationService reservationService;
    private final ReservationExpiryService reservationExpiryService;
    private final NaturalIdGenerator idGenerator;
    private final Clock clock;

    public CheckoutService(
            MemberRepository memberRepository,
            BookRepository bookRepository,
            BookCopyRepository bookCopyRepository,
            LoanRepository loanRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository,
            MemberCirculationGuard memberCirculationGuard,
            CopyLifecycleService copyLifecycleService,
            ReservationService reservationService,
            ReservationExpiryService reservationExpiryService,
            NaturalIdGenerator idGenerator,
            Clock clock
    ) {
        this.memberRepository = memberRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.memberCirculationGuard = memberCirculationGuard;
        this.copyLifecycleService = copyLifecycleService;
        this.reservationService = reservationService;
        this.reservationExpiryService = reservationExpiryService;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public EligibilityReport evaluate(String rawMemberId, String rawBarcode) {
        String memberId = normalize(rawMemberId);
        String barcode = normalize(rawBarcode);
        LocalDate today = LocalDate.now(clock);
        LocalDate dueDate = today.plusDays(LoanPolicy.STANDARD_LOAN_DAYS);

        List<CheckoutViolation> violations = new ArrayList<>();
        Member member = null;
        BookCopy copy = null;
        long activeLoanCount = 0;
        int quotaLimit = 0;
        long overdueLoanCount = 0;
        BigDecimal unpaidFineTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        if (!memberId.isEmpty()) {
            Optional<Member> foundMember = memberRepository.findByMemberIdIgnoreCase(memberId);
            if (foundMember.isEmpty()) {
                violations.add(new CheckoutViolation(
                        CheckoutViolationCode.MEMBER_NOT_FOUND,
                        "Member '" + memberId + "' was not found."
                ));
            } else {
                member = foundMember.get();
                if (!memberCirculationGuard.canBorrow(member.getStatus())) {
                    violations.add(new CheckoutViolation(
                            CheckoutViolationCode.MEMBER_SUSPENDED,
                            "Member " + member.getMemberId() + " is SUSPENDED and cannot borrow books (BR-011)."
                    ));
                }

                quotaLimit = LoanPolicy.maxLoansFor(member.getMemberType());
                activeLoanCount = loanRepository.countByMemberMemberIdAndStatus(member.getMemberId(), LoanStatus.ACTIVE);
                overdueLoanCount = loanRepository.countByMemberMemberIdAndStatusAndDueDateBefore(
                        member.getMemberId(), LoanStatus.ACTIVE, today);
                if (overdueLoanCount > 0) {
                    violations.add(new CheckoutViolation(
                            CheckoutViolationCode.OVERDUE_LOAN,
                            "Member has " + overdueLoanCount + " overdue active loan(s) (BR-011)."
                    ));
                }

                unpaidFineTotal = computePositiveUnpaidFineTotal(member.getMemberId());
                if (unpaidFineTotal.compareTo(BigDecimal.ZERO) > 0) {
                    violations.add(new CheckoutViolation(
                            CheckoutViolationCode.UNPAID_FINE,
                            "Member has unpaid fine(s) totaling " + unpaidFineTotal.toPlainString() + " TRY (BR-011)."
                    ));
                }

                if (activeLoanCount >= quotaLimit) {
                    violations.add(new CheckoutViolation(
                            CheckoutViolationCode.QUOTA_EXCEEDED,
                            "Borrowing quota reached (" + activeLoanCount + " / " + quotaLimit
                                    + " active loans for " + member.getMemberType() + ", BR-002)."
                    ));
                }
            }
        }

        if (!barcode.isEmpty()) {
            Optional<BookCopy> foundCopy = bookCopyRepository.findByBarcode(barcode);
            if (foundCopy.isEmpty()) {
                violations.add(new CheckoutViolation(
                        CheckoutViolationCode.COPY_NOT_FOUND,
                        "Copy barcode '" + barcode + "' was not found."
                ));
            } else {
                copy = foundCopy.get();
                Book book = copy.getBook();
                if (book.isReferenceOnly()) {
                    violations.add(new CheckoutViolation(
                            CheckoutViolationCode.REFERENCE_ONLY,
                            "Book '" + book.getTitle() + "' is a reference work, not for loan (BR-014)."
                    ));
                }

                if (copy.getStatus() == BookCopyStatus.RESERVED) {
                    Optional<Reservation> holdOpt = reservationRepository.findByReadyCopyBarcode(copy.getBarcode());
                    boolean eligibleHoldOwner = member != null
                            && holdOpt.isPresent()
                            && holdOpt.get().getStatus() == ReservationStatus.READY
                            && holdOpt.get().getHoldUntil() != null
                            && !today.isAfter(holdOpt.get().getHoldUntil())
                            && holdOpt.get().getMember().getMemberId().equalsIgnoreCase(member.getMemberId())
                            && Integer.valueOf(1).equals(holdOpt.get().getQueuePosition());
                    if (!eligibleHoldOwner) {
                        String holderInfo = holdOpt.map(r -> " for member " + r.getMember().getMemberId()).orElse("");
                        violations.add(new CheckoutViolation(
                                CheckoutViolationCode.COPY_NOT_AVAILABLE,
                                "Copy " + copy.getBarcode() + " is RESERVED" + holderInfo
                                        + "; only the position-1 hold owner may check out this copy (BR-013)."
                        ));
                    }
                } else if (copy.getStatus() != BookCopyStatus.AVAILABLE) {
                    violations.add(new CheckoutViolation(
                            CheckoutViolationCode.COPY_NOT_AVAILABLE,
                            "Copy " + copy.getBarcode() + " is currently " + copy.getStatus()
                                    + " and cannot be checked out (BR-017)."
                    ));
                }

                if (loanRepository.existsByBookCopyBarcodeAndStatus(copy.getBarcode(), LoanStatus.ACTIVE)) {
                    violations.add(new CheckoutViolation(
                            CheckoutViolationCode.ACTIVE_LOAN_EXISTS,
                            "Copy " + copy.getBarcode() + " already has an ACTIVE loan record (BR-017)."
                    ));
                }
            }
        }

        if (member != null && copy != null) {
            // Prevent borrowing a second copy of the same ISBN while holding an ACTIVE loan (UC-05, REV-S3-007).
            boolean alreadyBorrowedTitle = loanRepository.existsByMemberMemberIdAndBookCopyBookIsbn13AndStatus(
                    member.getMemberId(), copy.getBook().getIsbn13(), LoanStatus.ACTIVE);
            boolean hasActiveLoanCode = violations.stream()
                    .anyMatch(v -> v.code() == CheckoutViolationCode.ACTIVE_LOAN_EXISTS);
            if (alreadyBorrowedTitle && !hasActiveLoanCode) {
                violations.add(new CheckoutViolation(
                        CheckoutViolationCode.ACTIVE_LOAN_EXISTS,
                        "Member already holds an ACTIVE loan for title ISBN " + copy.getBook().getIsbn13() + " (UC-05)."
                ));
            }

            Optional<LocalDate> latestRenewedReturn = loanRepository.findLatestRenewedReturnDate(
                    member.getMemberId(),
                    copy.getBook().getIsbn13(),
                    LoanStatus.RETURNED
            );
            if (latestRenewedReturn.isPresent()) {
                LocalDate firstAllowedDate = latestRenewedReturn.get().plusDays(LoanPolicy.COOLDOWN_DAYS);
                if (today.isBefore(firstAllowedDate)) {
                    violations.add(new CheckoutViolation(
                            CheckoutViolationCode.COOLDOWN_ACTIVE,
                            "30-day post-renewal cooldown is active for ISBN " + copy.getBook().getIsbn13()
                                    + "; first allowed borrow date is " + firstAllowedDate + " (BR-006)."
                    ));
                }
            }
        }

        return new EligibilityReport(
                member != null ? member.getMemberId() : memberId,
                copy != null ? copy.getBarcode() : barcode,
                member,
                copy,
                activeLoanCount,
                quotaLimit,
                overdueLoanCount,
                unpaidFineTotal,
                today,
                dueDate,
                violations
        );
    }

    @Transactional
    public CheckoutResult checkout(String rawMemberId, String rawBarcode) {
        String normalizedBarcode = normalize(rawBarcode);
        // Acquire book lock before expiring holds / evaluating state to prevent concurrent race (REV-S3-002).
        if (!normalizedBarcode.isEmpty()) {
            bookCopyRepository.findBookIsbn13ByBarcode(normalizedBarcode)
                    .ifPresent(bookRepository::findByIsbn13ForUpdate);
        }
        reservationExpiryService.expireOverdueHolds();

        EligibilityReport report = evaluate(rawMemberId, rawBarcode);
        List<CheckoutViolation> violations = new ArrayList<>(report.getViolations());
        if (report.getMember() == null && report.getMemberId().isEmpty()) {
            violations.add(new CheckoutViolation(
                    CheckoutViolationCode.MEMBER_NOT_FOUND,
                    "Member ID is required."
            ));
        }
        if (report.getCopy() == null && report.getBarcode().isEmpty()) {
            violations.add(new CheckoutViolation(
                    CheckoutViolationCode.COPY_NOT_FOUND,
                    "Copy barcode is required."
            ));
        }
        if (!violations.isEmpty()) {
            throw new CheckoutRejectedException(violations);
        }

        Member member = report.getMember();
        BookCopy copy = report.getCopy();
        boolean wasReserved = copy.getStatus() == BookCopyStatus.RESERVED;
        LocalDate checkoutDate = report.getCheckoutDate();
        LocalDate dueDate = report.getDueDate();
        String nextLoanId = idGenerator.nextLoanId();

        Loan loan = new Loan(
                nextLoanId,
                member,
                copy,
                checkoutDate,
                dueDate,
                null,
                LoanStatus.ACTIVE,
                0,
                null,
                null,
                null
        );
        loanRepository.saveAndFlush(loan);

        if (wasReserved) {
            reservationService.fulfillReadyReservationOnCheckout(member, copy, loan, checkoutDate);
        }
        copyLifecycleService.changeStatus(copy.getBarcode(), BookCopyStatus.LOANED);

        String fullName = member.getFirstName() + " " + member.getLastName();
        return new CheckoutResult(
                nextLoanId,
                member.getMemberId(),
                fullName,
                copy.getBarcode(),
                copy.getBook().getTitle(),
                checkoutDate,
                dueDate
        );
    }

    private BigDecimal computePositiveUnpaidFineTotal(String memberId) {
        BigDecimal total = BigDecimal.ZERO;
        List<Fine> unpaidFines = fineRepository.findByLoanMemberMemberIdAndStatus(memberId, FineStatus.UNPAID);
        for (Fine fine : unpaidFines) {
            if (fine.getAmount() != null && fine.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                total = total.add(fine.getAmount());
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private String normalize(String raw) {
        return raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
    }
}
