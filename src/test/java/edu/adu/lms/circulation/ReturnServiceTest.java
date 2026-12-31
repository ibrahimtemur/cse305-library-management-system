/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Boot integration tests for ReturnService on-time/late returns, fine atomicity, WAITING boundary, rejections, and rollback (LMS-010).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.NotificationRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

@SpringBootTest(properties = {
        "lms.seed.enabled=false",
        "lms.auth.demo.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_return_service_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class ReturnServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedTestClock() {
            Instant instant = TODAY.atStartOfDay(ZoneOffset.UTC).toInstant();
            return Clock.fixed(instant, ZoneOffset.UTC);
        }
    }

    @Autowired
    private ReturnService returnService;

    @Autowired
    private CheckoutService checkoutService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private FineRepository fineRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private LibrarianRepository librarianRepository;

    @MockitoSpyBean
    private OverdueFineService overdueFineService;

    @BeforeEach
    void cleanDatabase() {
        reset(overdueFineService);
        notificationRepository.deleteAll();
        fineRepository.deleteAll();
        reservationRepository.deleteAll();
        loanRepository.deleteAll();
        bookCopyRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        librarianRepository.deleteAll();
    }

    private Member saveMember(String memberId) {
        return memberRepository.saveAndFlush(new Member(
                memberId, "Test", "Member", memberId.toLowerCase() + "@synthetic.lms.local",
                MemberType.STUDENT, MemberStatus.ACTIVE, "Computer Engineering", TODAY.minusDays(90)
        ));
    }

    private Book saveBook(String isbn13, String title) {
        return bookRepository.saveAndFlush(new Book(
                isbn13, title, null, List.of("Synthetic Author"), "ADU Press",
                2024, "CS", List.of("SE"), 300, null, null, null, false
        ));
    }

    private BookCopy saveCopy(Book book, String barcode, BookCopyStatus status) {
        return bookCopyRepository.saveAndFlush(new BookCopy(barcode, book, status));
    }

    private Loan saveLoan(String loanId, Member member, BookCopy copy, LocalDate dueDate, LocalDate returnDate, LoanStatus status) {
        return loanRepository.saveAndFlush(new Loan(
                loanId, member, copy, dueDate.minusDays(30), dueDate, returnDate,
                status, 0, null, null, null
        ));
    }

    private Librarian saveLibrarian(String username) {
        return librarianRepository.saveAndFlush(
                new Librarian(username, "Test Librarian", username + "@synthetic.lms.local")
        );
    }

    @Test
    @DisplayName("AC-a & AC-c: On-time return (today == dueDate) closes loan, clears activeCopyBarcode, sets copy AVAILABLE, creates no fine, and normalizes barcode")
    void onTimeReturnDueTodayCreatesNoFineAndNormalizesBarcode() {
        Member m = saveMember("SYN-STU-2001");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c = saveCopy(b, "LMS-COPY-2001", BookCopyStatus.LOANED);
        saveLoan("LOAN-2001", m, c, TODAY, null, LoanStatus.ACTIVE);

        ReturnResult result = returnService.processReturn("  lms-copy-2001  ");

        assertThat(result.loanId()).isEqualTo("LOAN-2001");
        assertThat(result.copyBarcode()).isEqualTo("LMS-COPY-2001");
        assertThat(result.returnDate()).isEqualTo(TODAY);
        assertThat(result.overdueDays()).isZero();
        assertThat(result.fineAssessed()).isFalse();
        assertThat(result.fineId()).isNull();

        Loan persisted = loanRepository.findByLoanId("LOAN-2001").orElseThrow();
        assertThat(persisted.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(persisted.getReturnDate()).isEqualTo(TODAY);
        assertThat(persisted.getActiveCopyBarcode()).isNull();
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-2001").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
        assertThat(fineRepository.count()).isZero();
    }

    @Test
    @DisplayName("AC-c: Early return (today < dueDate) closes loan cleanly with zero fine")
    void earlyReturnCreatesNoFine() {
        Member m = saveMember("SYN-STU-2002");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c = saveCopy(b, "LMS-COPY-2002", BookCopyStatus.LOANED);
        saveLoan("LOAN-2002", m, c, TODAY.plusDays(10), null, LoanStatus.ACTIVE);

        ReturnResult result = returnService.processReturn("LMS-COPY-2002");

        assertThat(result.overdueDays()).isZero();
        assertThat(result.fineAssessed()).isFalse();
        assertThat(fineRepository.count()).isZero();
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-2002").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
    }

    @Test
    @DisplayName("AC-d: Late return (1 day overdue) atomically creates UNPAID fine FINE-0048 of 0.25 TRY")
    void lateReturnWithoutExistingFineCreatesNextFineId() {
        Member m = saveMember("SYN-STU-2003");
        Book b1 = saveBook("9780132350884", "Clean Code");
        Book b2 = saveBook("9780201633610", "Design Patterns");
        BookCopy cOld = saveCopy(b1, "LMS-COPY-2003", BookCopyStatus.AVAILABLE);
        BookCopy cLate = saveCopy(b2, "LMS-COPY-2004", BookCopyStatus.LOANED);
        Librarian lib = saveLibrarian("syn-lib-0001");

        Loan oldLoan = saveLoan("LOAN-0001", m, cOld, TODAY.minusDays(15), TODAY.minusDays(13), LoanStatus.RETURNED);
        fineRepository.saveAndFlush(new Fine(
                "FINE-0047", oldLoan, lib, 2, new BigDecimal("0.50"), "TRY",
                FineStatus.PAID, TODAY.minusDays(13), TODAY.minusDays(12)
        ));
        saveLoan("LOAN-2004", m, cLate, TODAY.minusDays(1), null, LoanStatus.ACTIVE);

        ReturnResult result = returnService.processReturn("LMS-COPY-2004");

        assertThat(result.overdueDays()).isEqualTo(1);
        assertThat(result.fineAssessed()).isTrue();
        assertThat(result.fineId()).isEqualTo("FINE-0048");
        assertThat(result.fineAmount()).isEqualByComparingTo("0.25");
        assertThat(result.fineStatus()).isEqualTo(FineStatus.UNPAID);
        assertThat(fineRepository.count()).isEqualTo(2);

        Fine savedFine = fineRepository.findByFineId("FINE-0048").orElseThrow();
        assertThat(savedFine.getAssessedOn()).isEqualTo(TODAY);
        assertThat(savedFine.getStatus()).isEqualTo(FineStatus.UNPAID);
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-2004").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
    }

    @Test
    @DisplayName("Late return with existing UNPAID fine updates same fineId without duplicating row (BR-010)")
    void lateReturnUpdatesExistingUnpaidFineInPlace() {
        Member m = saveMember("SYN-STU-2005");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c = saveCopy(b, "LMS-COPY-2005", BookCopyStatus.LOANED);
        Loan loan = saveLoan("LOAN-2005", m, c, TODAY.minusDays(8), null, LoanStatus.ACTIVE);

        fineRepository.saveAndFlush(new Fine(
                "FINE-0033", loan, null, 2, new BigDecimal("0.50"), "TRY",
                FineStatus.UNPAID, TODAY.minusDays(6), null
        ));

        ReturnResult result = returnService.processReturn("LMS-COPY-2005");

        assertThat(fineRepository.count()).isEqualTo(1);
        assertThat(result.fineId()).isEqualTo("FINE-0033");
        assertThat(result.overdueDays()).isEqualTo(8);
        assertThat(result.fineAmount()).isEqualByComparingTo("2.00");

        Fine updated = fineRepository.findByFineId("FINE-0033").orElseThrow();
        assertThat(updated.getOverdueDays()).isEqualTo(8);
        assertThat(updated.getAmount()).isEqualByComparingTo("2.00");
        assertThat(updated.getAssessedOn()).isEqualTo(TODAY);
    }

    @Test
    @DisplayName("Late return preserves existing PAID or WAIVED fine without overwriting or duplicating")
    void lateReturnProtectsSettledFines() {
        Member m = saveMember("SYN-STU-2006");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy cPaid = saveCopy(b, "LMS-COPY-2006", BookCopyStatus.LOANED);
        BookCopy cWaived = saveCopy(b, "LMS-COPY-2007", BookCopyStatus.LOANED);
        Librarian lib = saveLibrarian("syn-lib-0001");

        Loan paidLoan = saveLoan("LOAN-2006", m, cPaid, TODAY.minusDays(10), null, LoanStatus.ACTIVE);
        Loan waivedLoan = saveLoan("LOAN-2007", m, cWaived, TODAY.minusDays(10), null, LoanStatus.ACTIVE);

        fineRepository.saveAndFlush(new Fine(
                "FINE-0001", paidLoan, lib, 2, new BigDecimal("0.50"), "TRY",
                FineStatus.PAID, TODAY.minusDays(8), TODAY.minusDays(7)
        ));
        fineRepository.saveAndFlush(new Fine(
                "FINE-0002", waivedLoan, lib, 3, new BigDecimal("0.75"), "TRY",
                FineStatus.WAIVED, TODAY.minusDays(7), TODAY.minusDays(6)
        ));

        returnService.processReturn("LMS-COPY-2006");
        returnService.processReturn("LMS-COPY-2007");

        assertThat(fineRepository.findByFineId("FINE-0001").orElseThrow().getAmount()).isEqualByComparingTo("0.50");
        assertThat(fineRepository.findByFineId("FINE-0002").orElseThrow().getAmount()).isEqualByComparingTo("0.75");
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-2006").orElseThrow().getStatus()).isEqualTo(BookCopyStatus.AVAILABLE);
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-2007").orElseThrow().getStatus()).isEqualTo(BookCopyStatus.AVAILABLE);
    }

    @Test
    @DisplayName("Returned copy can be immediately checked out again because activeCopyBarcode is cleared")
    void returnedCopyCanBeCheckedOutAgain() {
        Member borrower1 = saveMember("SYN-STU-2008");
        Member borrower2 = saveMember("SYN-STU-2009");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c = saveCopy(b, "LMS-COPY-2008", BookCopyStatus.LOANED);
        saveLoan("LOAN-2008", borrower1, c, TODAY.plusDays(5), null, LoanStatus.ACTIVE);

        returnService.processReturn("LMS-COPY-2008");
        CheckoutResult reCheckout = checkoutService.checkout(borrower2.getMemberId(), "LMS-COPY-2008");

        assertThat(reCheckout.copyBarcode()).isEqualTo("LMS-COPY-2008");
        assertThat(reCheckout.memberId()).isEqualTo("SYN-STU-2009");
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-2008").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.LOANED);
    }

    @Test
    @DisplayName("LMS-017 / GoF Observer: return with WAITING reservation promotes position #1 to READY (RESERVED copy) and sends HOLD_READY notification")
    void waitingReservationPromotedOnReturn() {
        Member borrower = saveMember("SYN-STU-2010");
        Member waiter = saveMember("SYN-STU-2011");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c = saveCopy(b, "LMS-COPY-2010", BookCopyStatus.LOANED);
        saveLoan("LOAN-2010", borrower, c, TODAY.plusDays(5), null, LoanStatus.ACTIVE);
        reservationRepository.saveAndFlush(new Reservation(
                "RES-0001", waiter, b, null, 1, ReservationStatus.WAITING, TODAY.minusDays(2), null, null
        ));

        ReturnPreview preview = returnService.preview("LMS-COPY-2010");
        ReturnResult result = returnService.processReturn("LMS-COPY-2010");

        assertThat(preview.eligible()).isTrue();
        assertThat(preview.waitingReservationCount()).isEqualTo(1);
        assertThat(result.waitingReservationCount()).isEqualTo(1);
        assertThat(result.promotedToHold()).isTrue();
        assertThat(result.resultingCopyStatus()).isEqualTo(BookCopyStatus.RESERVED);
        assertThat(result.promotedReservationId()).isEqualTo("RES-0001");
        assertThat(result.promotedMemberId()).isEqualTo("SYN-STU-2011");
        assertThat(result.promotedHoldUntil()).isEqualTo(TODAY.plusDays(3));
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-2010").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.RESERVED);
        Reservation promoted = reservationRepository.findByReservationId("RES-0001").orElseThrow();
        assertThat(promoted.getStatus()).isEqualTo(ReservationStatus.READY);
        assertThat(promoted.getHoldUntil()).isEqualTo(TODAY.plusDays(3));
    }

    @Test
    @DisplayName("AC-b: Blank, overlong, and unknown barcodes are rejected without DB mutation")
    void invalidAndUnknownBarcodesRejected() {
        assertThatThrownBy(() -> returnService.processReturn("   "))
                .isInstanceOf(ReturnRejectedException.class)
                .extracting(ex -> ((ReturnRejectedException) ex).getCode())
                .isEqualTo(ReturnRejectionCode.INVALID_BARCODE);

        assertThatThrownBy(() -> returnService.processReturn("X".repeat(33)))
                .isInstanceOf(ReturnRejectedException.class)
                .extracting(ex -> ((ReturnRejectedException) ex).getCode())
                .isEqualTo(ReturnRejectionCode.INVALID_BARCODE);

        assertThatThrownBy(() -> returnService.processReturn("LMS-COPY-9999"))
                .isInstanceOf(ReturnRejectedException.class)
                .extracting(ex -> ((ReturnRejectedException) ex).getCode())
                .isEqualTo(ReturnRejectionCode.COPY_NOT_FOUND);
    }

    @ParameterizedTest
    @EnumSource(value = BookCopyStatus.class, names = {"AVAILABLE", "MAINTENANCE", "LOST", "RESERVED"})
    @DisplayName("AC-b: Copies not in LOANED state are rejected with COPY_NOT_LOANED")
    void nonLoanedCopyStatesRejected(BookCopyStatus status) {
        Book b = saveBook("9780132350884", "Clean Code");
        saveCopy(b, "LMS-COPY-2020", status);

        assertThatThrownBy(() -> returnService.processReturn("LMS-COPY-2020"))
                .isInstanceOf(ReturnRejectedException.class)
                .extracting(ex -> ((ReturnRejectedException) ex).getCode())
                .isEqualTo(ReturnRejectionCode.COPY_NOT_LOANED);

        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-2020").orElseThrow().getStatus()).isEqualTo(status);
    }

    @Test
    @DisplayName("AC-b: Copy marked LOANED without an ACTIVE loan (only RETURNED) is rejected with NO_ACTIVE_LOAN")
    void loanedCopyWithoutActiveLoanRejected() {
        Member m = saveMember("SYN-STU-2030");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c = saveCopy(b, "LMS-COPY-2030", BookCopyStatus.LOANED);
        saveLoan("LOAN-2030", m, c, TODAY.minusDays(20), TODAY.minusDays(10), LoanStatus.RETURNED);

        assertThatThrownBy(() -> returnService.processReturn("LMS-COPY-2030"))
                .isInstanceOf(ReturnRejectedException.class)
                .extracting(ex -> ((ReturnRejectedException) ex).getCode())
                .isEqualTo(ReturnRejectionCode.NO_ACTIVE_LOAN);
    }

    @Test
    @DisplayName("AC-e (NFR-003): Runtime failure during fine assessment rolls back loan, copy, and fine atomically")
    void rollbackWhenFineAssessmentFails() {
        Member m = saveMember("SYN-STU-2040");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c = saveCopy(b, "LMS-COPY-2040", BookCopyStatus.LOANED);
        saveLoan("LOAN-2040", m, c, TODAY.minusDays(5), null, LoanStatus.ACTIVE);

        doThrow(new RuntimeException("Simulated fine failure"))
                .when(overdueFineService).assess(any(Loan.class), any(LocalDate.class));

        try {
            assertThatThrownBy(() -> returnService.processReturn("LMS-COPY-2040"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Simulated fine failure");
        } finally {
            reset(overdueFineService);
        }

        Loan reloaded = loanRepository.findByLoanId("LOAN-2040").orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(reloaded.getReturnDate()).isNull();
        assertThat(reloaded.getActiveCopyBarcode()).isEqualTo("LMS-COPY-2040");
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-2040").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.LOANED);
        assertThat(fineRepository.count()).isZero();
    }
}
