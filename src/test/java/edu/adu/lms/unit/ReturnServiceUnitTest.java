/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for ReturnService preview, rejection guards, BookReturnedEvent publishing, and fine assessment (LMS-010, LMS-017).
 */
package edu.adu.lms.unit;

import edu.adu.lms.circulation.BookReturnedEvent;
import edu.adu.lms.circulation.FineAssessment;
import edu.adu.lms.circulation.OverdueFineService;
import edu.adu.lms.circulation.ReturnPreview;
import edu.adu.lms.circulation.ReturnRejectedException;
import edu.adu.lms.circulation.ReturnRejectionCode;
import edu.adu.lms.circulation.ReturnResult;
import edu.adu.lms.circulation.ReturnService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReturnServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock private BookCopyRepository bookCopyRepository;
    @Mock private BookRepository bookRepository;
    @Mock private LoanRepository loanRepository;
    @Mock private FineRepository fineRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private OverdueFineService overdueFineService;
    @Mock private ApplicationEventPublisher eventPublisher;

    private ReturnService service;
    private Member member;
    private Book book;
    private BookCopy copy;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new ReturnService(bookCopyRepository, bookRepository, loanRepository, fineRepository,
                reservationRepository, overdueFineService, eventPublisher, clock);
        member = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        copy = new BookCopy("LMS-COPY-1001", book, BookCopyStatus.LOANED);
    }

    @Test
    @DisplayName("preview rejects blank, overly long, missing, non-LOANED, and loan-less copies")
    void previewRejectsInvalidCopies() {
        assertThat(service.preview(" ").rejectionCode()).isEqualTo(ReturnRejectionCode.INVALID_BARCODE);
        assertThat(service.preview("A".repeat(40)).rejectionCode()).isEqualTo(ReturnRejectionCode.INVALID_BARCODE);

        when(bookCopyRepository.findByBarcode("LMS-COPY-9999")).thenReturn(Optional.empty());
        assertThat(service.preview("LMS-COPY-9999").rejectionCode()).isEqualTo(ReturnRejectionCode.COPY_NOT_FOUND);

        BookCopy avail = new BookCopy("LMS-COPY-1002", book, BookCopyStatus.AVAILABLE);
        when(bookCopyRepository.findByBarcode("LMS-COPY-1002")).thenReturn(Optional.of(avail));
        assertThat(service.preview("LMS-COPY-1002").rejectionCode()).isEqualTo(ReturnRejectionCode.COPY_NOT_LOANED);

        when(bookCopyRepository.findByBarcode("LMS-COPY-1001")).thenReturn(Optional.of(copy));
        when(loanRepository.findByBookCopyBarcodeAndStatus("LMS-COPY-1001", LoanStatus.ACTIVE)).thenReturn(Optional.empty());
        assertThat(service.preview("LMS-COPY-1001").rejectionCode()).isEqualTo(ReturnRejectionCode.NO_ACTIVE_LOAN);
    }

    @Test
    @DisplayName("preview returns valid overdue assessment and waiting count")
    void previewValidOverdue() {
        Loan loan = new Loan("L1", member, copy, TODAY.minusDays(34), TODAY.minusDays(4), null, LoanStatus.ACTIVE, 0, null, null, null);
        when(bookCopyRepository.findByBarcode("LMS-COPY-1001")).thenReturn(Optional.of(copy));
        when(loanRepository.findByBookCopyBarcodeAndStatus("LMS-COPY-1001", LoanStatus.ACTIVE)).thenReturn(Optional.of(loan));
        when(overdueFineService.preview(loan, TODAY)).thenReturn(new FineAssessment(TODAY, 4, new BigDecimal("1.00"), "TRY", true));
        when(fineRepository.findByLoanLoanId("L1")).thenReturn(Optional.empty());
        when(reservationRepository.countByBookIsbn13AndStatus(book.getIsbn13(), ReservationStatus.WAITING)).thenReturn(2L);

        ReturnPreview preview = service.preview("lms-copy-1001");
        assertThat(preview.eligible()).isTrue();
        assertThat(preview.overdueDays()).isEqualTo(4);
        assertThat(preview.waitingReservationCount()).isEqualTo(2L);
    }

    @Test
    @DisplayName("processReturn closes loan, publishes BookReturnedEvent, and assesses fine")
    void processReturnPublishesEvent() {
        Loan loan = new Loan("L1", member, copy, TODAY.minusDays(20), TODAY.plusDays(10), null, LoanStatus.ACTIVE, 0, null, null, null);
        when(bookCopyRepository.findByBarcode("LMS-COPY-1001")).thenReturn(Optional.of(copy));
        when(loanRepository.findByBookCopyBarcodeAndStatus("LMS-COPY-1001", LoanStatus.ACTIVE)).thenReturn(Optional.of(loan));
        when(loanRepository.saveAndFlush(loan)).thenReturn(loan);
        when(overdueFineService.preview(loan, TODAY)).thenReturn(new FineAssessment(TODAY, 0, BigDecimal.ZERO.setScale(2), "TRY", false));
        when(overdueFineService.assess(loan, TODAY)).thenReturn(Optional.empty());
        when(reservationRepository.countByBookIsbn13AndStatus(book.getIsbn13(), ReservationStatus.WAITING)).thenReturn(0L);

        ReturnResult res = service.processReturn("LMS-COPY-1001");
        assertThat(res.loanId()).isEqualTo("L1");
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(loan.getReturnDate()).isEqualTo(TODAY);
        verify(eventPublisher).publishEvent(any(BookReturnedEvent.class));
    }

    @Test
    @DisplayName("processReturn throws ReturnRejectedException for blank barcode")
    void processReturnRejectsBlank() {
        assertThatThrownBy(() -> service.processReturn(""))
                .isInstanceOf(ReturnRejectedException.class);
    }
}
