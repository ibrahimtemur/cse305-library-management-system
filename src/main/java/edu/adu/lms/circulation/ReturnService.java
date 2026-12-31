/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Transactional desk return service publishing BookReturnedEvent (GoF Observer) for hold promotion or AVAILABLE restoration and atomic fine assessment (LMS-010, LMS-017).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class ReturnService {

    public static final int MAX_BARCODE_LENGTH = 32;

    private final BookCopyRepository bookCopyRepository;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final OverdueFineService overdueFineService;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public ReturnService(
            BookCopyRepository bookCopyRepository,
            BookRepository bookRepository,
            LoanRepository loanRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository,
            OverdueFineService overdueFineService,
            ApplicationEventPublisher eventPublisher,
            Clock clock
    ) {
        this.bookCopyRepository = bookCopyRepository;
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.overdueFineService = overdueFineService;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    public static String normalizeBarcode(String raw) {
        return raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public ReturnPreview preview(String rawBarcode) {
        String barcode = normalizeBarcode(rawBarcode);
        LocalDate today = LocalDate.now(clock);

        if (barcode.isEmpty()) {
            return rejectedPreview(barcode, ReturnRejectionCode.INVALID_BARCODE,
                    "Please enter a copy barcode.", null, today);
        }
        if (barcode.length() > MAX_BARCODE_LENGTH) {
            return rejectedPreview(barcode, ReturnRejectionCode.INVALID_BARCODE,
                    "Copy barcode must be at most " + MAX_BARCODE_LENGTH + " characters.", null, today);
        }

        Optional<BookCopy> copyOpt = bookCopyRepository.findByBarcode(barcode);
        if (copyOpt.isEmpty()) {
            return rejectedPreview(barcode, ReturnRejectionCode.COPY_NOT_FOUND,
                    "Copy barcode '" + barcode + "' was not found.", null, today);
        }

        BookCopy copy = copyOpt.get();
        if (copy.getStatus() != BookCopyStatus.LOANED) {
            return rejectedPreview(barcode, ReturnRejectionCode.COPY_NOT_LOANED,
                    "Copy " + copy.getBarcode() + " is currently " + copy.getStatus()
                            + " and cannot be returned (only LOANED copies may be returned).",
                    copy.getStatus(), today);
        }

        Optional<Loan> activeLoanOpt = loanRepository.findByBookCopyBarcodeAndStatus(copy.getBarcode(), LoanStatus.ACTIVE);
        if (activeLoanOpt.isEmpty()) {
            return rejectedPreview(barcode, ReturnRejectionCode.NO_ACTIVE_LOAN,
                    "Copy " + copy.getBarcode() + " has no ACTIVE loan record to close.",
                    copy.getStatus(), today);
        }

        Loan loan = activeLoanOpt.get();
        Book book = copy.getBook();
        Member member = loan.getMember();
        FineAssessment assessment = overdueFineService.preview(loan, today);
        Optional<Fine> existingFineOpt = fineRepository.findByLoanLoanId(loan.getLoanId());
        long waitingCount = reservationRepository.countByBookIsbn13AndStatus(book.getIsbn13(), ReservationStatus.WAITING);

        return new ReturnPreview(
                barcode,
                true,
                null,
                null,
                loan.getLoanId(),
                copy.getBarcode(),
                copy.getStatus(),
                book.getIsbn13(),
                book.getTitle(),
                formatAuthors(book),
                member.getMemberId(),
                member.getFirstName() + " " + member.getLastName(),
                member.getMemberType(),
                loan.getCheckoutDate(),
                loan.getDueDate(),
                today,
                assessment.overdueDays(),
                assessment.amount(),
                assessment.currency(),
                existingFineOpt.map(Fine::getFineId).orElse(null),
                existingFineOpt.map(Fine::getStatus).orElse(null),
                waitingCount
        );
    }

    @Transactional
    public ReturnResult processReturn(String rawBarcode) {
        String barcode = normalizeBarcode(rawBarcode);
        if (barcode.isEmpty()) {
            throw new ReturnRejectedException(
                    ReturnRejectionCode.INVALID_BARCODE,
                    "Please enter a copy barcode."
            );
        }
        if (barcode.length() > MAX_BARCODE_LENGTH) {
            throw new ReturnRejectedException(
                    ReturnRejectionCode.INVALID_BARCODE,
                    "Copy barcode must be at most " + MAX_BARCODE_LENGTH + " characters."
            );
        }

        // Acquire book lock before reading BookCopy/Loan to serialize return vs renewal/checkout (REV-S3-003).
        bookCopyRepository.findBookIsbn13ByBarcode(barcode)
                .ifPresent(bookRepository::findByIsbn13ForUpdate);

        BookCopy copy = bookCopyRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ReturnRejectedException(
                        ReturnRejectionCode.COPY_NOT_FOUND,
                        "Copy barcode '" + barcode + "' was not found."
                ));

        if (copy.getStatus() != BookCopyStatus.LOANED) {
            throw new ReturnRejectedException(
                    ReturnRejectionCode.COPY_NOT_LOANED,
                    "Copy " + copy.getBarcode() + " is currently " + copy.getStatus()
                            + " and cannot be returned (only LOANED copies may be returned)."
            );
        }

        Loan loan = loanRepository.findByBookCopyBarcodeAndStatus(copy.getBarcode(), LoanStatus.ACTIVE)
                .orElseThrow(() -> new ReturnRejectedException(
                        ReturnRejectionCode.NO_ACTIVE_LOAN,
                        "Copy " + copy.getBarcode() + " has no ACTIVE loan record to close."
                ));

        LocalDate today = LocalDate.now(clock);
        loan.setReturnDate(today);
        loan.setStatus(LoanStatus.RETURNED);
        loanRepository.saveAndFlush(loan);

        Book book = copy.getBook();
        long waitingBefore = reservationRepository.countByBookIsbn13AndStatus(book.getIsbn13(), ReservationStatus.WAITING);

        // Publish BookReturnedEvent synchronously inside the same transaction (GoF Observer, DEC-31 / LMS-017).
        BookReturnedEvent returnedEvent = new BookReturnedEvent(book.getIsbn13(), copy.getBarcode(), today);
        eventPublisher.publishEvent(returnedEvent);

        Optional<Fine> assessedFineOpt = overdueFineService.assess(loan, today);
        FineAssessment assessment = overdueFineService.preview(loan, today);
        Member member = loan.getMember();

        BookCopyStatus resultingStatus = returnedEvent.isPromotedToHold()
                ? BookCopyStatus.RESERVED
                : BookCopyStatus.AVAILABLE;
        LocalDate firstAllowedBorrowDate = (loan.getRenewalCount() != null && loan.getRenewalCount() >= 1)
                ? today.plusDays(LoanPolicy.COOLDOWN_DAYS)
                : null;

        return new ReturnResult(
                loan.getLoanId(),
                copy.getBarcode(),
                book.getIsbn13(),
                book.getTitle(),
                member.getMemberId(),
                member.getFirstName() + " " + member.getLastName(),
                loan.getCheckoutDate(),
                loan.getDueDate(),
                today,
                assessment.overdueDays(),
                assessedFineOpt.isPresent(),
                assessedFineOpt.map(Fine::getFineId).orElse(null),
                assessedFineOpt.map(Fine::getAmount).orElse(BigDecimal.ZERO.setScale(2)),
                assessedFineOpt.map(Fine::getStatus).orElse(null),
                FineCalculator.CURRENCY,
                waitingBefore,
                resultingStatus,
                returnedEvent.getPromotedReservationId(),
                returnedEvent.getPromotedMemberId(),
                returnedEvent.getHoldUntil(),
                firstAllowedBorrowDate
        );
    }

    private ReturnPreview rejectedPreview(
            String normalizedBarcode,
            ReturnRejectionCode code,
            String message,
            BookCopyStatus status,
            LocalDate today
    ) {
        return new ReturnPreview(
                normalizedBarcode,
                false,
                code,
                message,
                null,
                normalizedBarcode.isEmpty() ? null : normalizedBarcode,
                status,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                today,
                0,
                BigDecimal.ZERO.setScale(2),
                FineCalculator.CURRENCY,
                null,
                null,
                0
        );
    }

    private String formatAuthors(Book book) {
        List<String> authors = book.getAuthors();
        if (authors == null || authors.isEmpty()) {
            return "Unknown Author";
        }
        return String.join(", ", authors);
    }
}
