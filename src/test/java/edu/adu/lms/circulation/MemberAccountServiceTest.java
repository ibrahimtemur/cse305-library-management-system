/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Boot integration tests for MemberAccountService covering loans, history, BR-006 cooldowns, fines, read-only reservations, and blocks (LMS-013).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.admin.MemberNotFoundException;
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
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "lms.seed.enabled=false",
        "lms.auth.demo.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_member_account_service_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class MemberAccountServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 24);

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
    private MemberAccountService memberAccountService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LibrarianRepository librarianRepository;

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

    private Librarian librarian;

    @BeforeEach
    void cleanDb() {
        fineRepository.deleteAll();
        reservationRepository.deleteAll();
        loanRepository.deleteAll();
        bookCopyRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        librarianRepository.deleteAll();

        librarian = librarianRepository.save(
                new Librarian("syn-lib-test", "Test Librarian", "syn-lib-test@synthetic.lms.local")
        );
    }

    private Member saveMember(String memberId, MemberType type, MemberStatus status) {
        return memberRepository.save(new Member(
                memberId,
                "Synth",
                memberId,
                memberId.toLowerCase() + "@synthetic.lms.local",
                type,
                status,
                "Computer Engineering",
                LocalDate.of(2025, 1, 10)
        ));
    }

    private Book saveBook(String isbn13, String title) {
        return bookRepository.save(new Book(
                isbn13,
                title,
                null,
                List.of("Author One"),
                "ADU Press",
                2024,
                "Computer Science",
                List.of("Software Engineering"),
                320,
                null,
                null,
                "OL-TEST-" + isbn13,
                false
        ));
    }

    private BookCopy saveCopy(String barcode, Book book, BookCopyStatus status) {
        return bookCopyRepository.save(new BookCopy(barcode, book, status));
    }

    @Test
    @DisplayName("AC-a (BR-007): active loans compute live overdue days and uncapped fine preview via FineCalculator")
    void activeLoansComputeLiveOverdueAndFinePreview() {
        Member member = saveMember("SYN-STU-1001", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book b1 = saveBook("9780000000001", "On Time Book");
        Book b2 = saveBook("9780000000002", "Overdue Book");
        BookCopy c1 = saveCopy("BC-1001", b1, BookCopyStatus.LOANED);
        BookCopy c2 = saveCopy("BC-1002", b2, BookCopyStatus.LOANED);

        loanRepository.save(new Loan("LN-ON-TIME", member, c1,
                TODAY.minusDays(10), TODAY.plusDays(20), null, LoanStatus.ACTIVE, 0, null, null, null));
        loanRepository.save(new Loan("LN-OVERDUE", member, c2,
                TODAY.minusDays(40), TODAY.minusDays(10), null, LoanStatus.ACTIVE, 0, null, null, null));

        MemberAccountView view = memberAccountService.loadByMemberId("SYN-STU-1001");

        assertThat(view.quotaLimit()).isEqualTo(3);
        assertThat(view.activeLoanCount()).isEqualTo(2);
        assertThat(view.overdueLoanCount()).isEqualTo(1);
        assertThat(view.eligibleToBorrow()).isFalse();
        assertThat(view.circulationBlocks()).anyMatch(msg -> msg.contains("BR-004"));

        assertThat(view.activeLoans()).hasSize(2);
        MemberAccountView.ActiveLoanRow overdueRow = view.activeLoans().get(0);
        assertThat(overdueRow.loanId()).isEqualTo("LN-OVERDUE");
        assertThat(overdueRow.overdue()).isTrue();
        assertThat(overdueRow.overdueDays()).isEqualTo(10);
        assertThat(overdueRow.accruedFineAmount()).isEqualByComparingTo("2.50");
        assertThat(overdueRow.currency()).isEqualTo("TRY");

        MemberAccountView.ActiveLoanRow onTimeRow = view.activeLoans().get(1);
        assertThat(onTimeRow.loanId()).isEqualTo("LN-ON-TIME");
        assertThat(onTimeRow.overdue()).isFalse();
        assertThat(onTimeRow.overdueDays()).isZero();
        assertThat(onTimeRow.accruedFineAmount()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("AC-b: closed loan history lists RETURNED and LOST loans newest first")
    void loanHistoryOrdersReturnedAndLostNewestFirst() {
        Member member = saveMember("SYN-STU-1002", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook("9780000000003", "History Book");
        BookCopy c1 = saveCopy("BC-2001", book, BookCopyStatus.AVAILABLE);
        BookCopy c2 = saveCopy("BC-2002", book, BookCopyStatus.LOST);
        BookCopy c3 = saveCopy("BC-2003", book, BookCopyStatus.AVAILABLE);

        loanRepository.save(new Loan("LN-OLD-RET", member, c1,
                TODAY.minusDays(90), TODAY.minusDays(60), TODAY.minusDays(50),
                LoanStatus.RETURNED, 0, null, null, null));
        loanRepository.save(new Loan("LN-MID-LOST", member, c2,
                TODAY.minusDays(60), TODAY.minusDays(30), null,
                LoanStatus.LOST, 0, null, TODAY.minusDays(20), new BigDecimal("100.00")));
        loanRepository.save(new Loan("LN-NEW-RET", member, c3,
                TODAY.minusDays(35), TODAY.minusDays(5), TODAY.minusDays(5),
                LoanStatus.RETURNED, 0, null, null, null));

        MemberAccountView view = memberAccountService.loadByMemberId("SYN-STU-1002");

        assertThat(view.loanHistory())
                .extracting(MemberAccountView.LoanHistoryRow::loanId)
                .containsExactly("LN-NEW-RET", "LN-MID-LOST", "LN-OLD-RET");
        assertThat(view.loanHistory().get(1).status()).isEqualTo(LoanStatus.LOST);
        assertThat(view.loanHistory().get(1).closedDate()).isEqualTo(TODAY.minusDays(20));
    }

    @Test
    @DisplayName("AC-c (BR-006): cooldown matches CheckoutService boundary strictly (today < returnDate + 30)")
    void cooldownRespectsExactThirtyDayBoundaryAndLatestReturnDate() {
        Member member = saveMember("SYN-STU-1003", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book activeCd = saveBook("9780000000004", "Active Cooldown Title");
        Book boundaryCd = saveBook("9780000000005", "Boundary Expired Title");
        Book noRenewBook = saveBook("9780000000006", "Non-Renewed Title");

        BookCopy c1 = saveCopy("BC-3001", activeCd, BookCopyStatus.AVAILABLE);
        BookCopy c2 = saveCopy("BC-3002", activeCd, BookCopyStatus.AVAILABLE);
        BookCopy c3 = saveCopy("BC-3003", boundaryCd, BookCopyStatus.AVAILABLE);
        BookCopy c4 = saveCopy("BC-3004", noRenewBook, BookCopyStatus.AVAILABLE);

        // Older renewed return for activeCd
        loanRepository.save(new Loan("LN-CD-OLD", member, c1,
                TODAY.minusDays(70), TODAY.minusDays(40), TODAY.minusDays(25),
                LoanStatus.RETURNED, 1, TODAY.minusDays(45), null, null));
        // Latest renewed return for activeCd (10 days ago -> 20 days remaining)
        loanRepository.save(new Loan("LN-CD-NEW", member, c2,
                TODAY.minusDays(50), TODAY.minusDays(20), TODAY.minusDays(10),
                LoanStatus.RETURNED, 1, TODAY.minusDays(25), null, null));
        // Returned exactly 30 days ago -> cooldown expired today (today == returnDate + 30)
        loanRepository.save(new Loan("LN-CD-EXACT", member, c3,
                TODAY.minusDays(60), TODAY.minusDays(30), TODAY.minusDays(30),
                LoanStatus.RETURNED, 1, TODAY.minusDays(40), null, null));
        // Returned 5 days ago with renewalCount = 0 -> NOT a cooldown
        loanRepository.save(new Loan("LN-NO-RENEW", member, c4,
                TODAY.minusDays(20), TODAY.plusDays(10), TODAY.minusDays(5),
                LoanStatus.RETURNED, 0, null, null, null));

        MemberAccountView view = memberAccountService.loadByMemberId("SYN-STU-1003");

        assertThat(view.activeCooldownCount()).isEqualTo(1);
        assertThat(view.activeCooldowns()).hasSize(1);
        MemberAccountView.CooldownRow cd = view.activeCooldowns().get(0);
        assertThat(cd.isbn13()).isEqualTo("9780000000004");
        assertThat(cd.bookTitle()).isEqualTo("Active Cooldown Title");
        assertThat(cd.returnedOn()).isEqualTo(TODAY.minusDays(10));
        assertThat(cd.firstAllowedBorrowDate()).isEqualTo(TODAY.plusDays(20));
        assertThat(cd.daysRemaining()).isEqualTo(20);
    }

    @Test
    @DisplayName("AC-d (BR-010): fines list includes UNPAID, PAID, WAIVED and totals only UNPAID amounts")
    void finesIncludeAllStatusesAndSumOnlyUnpaid() {
        Member member = saveMember("SYN-STU-1004", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook("9780000000007", "Fine Book");
        BookCopy c1 = saveCopy("BC-4001", book, BookCopyStatus.AVAILABLE);
        BookCopy c2 = saveCopy("BC-4002", book, BookCopyStatus.AVAILABLE);
        BookCopy c3 = saveCopy("BC-4003", book, BookCopyStatus.AVAILABLE);

        Loan l1 = loanRepository.save(new Loan("LN-F1", member, c1,
                TODAY.minusDays(60), TODAY.minusDays(30), TODAY.minusDays(20),
                LoanStatus.RETURNED, 0, null, null, null));
        Loan l2 = loanRepository.save(new Loan("LN-F2", member, c2,
                TODAY.minusDays(50), TODAY.minusDays(20), TODAY.minusDays(16),
                LoanStatus.RETURNED, 0, null, null, null));
        Loan l3 = loanRepository.save(new Loan("LN-F3", member, c3,
                TODAY.minusDays(45), TODAY.minusDays(15), TODAY.minusDays(10),
                LoanStatus.RETURNED, 0, null, null, null));

        fineRepository.save(new Fine("FN-UNPAID", l1, null, 10, new BigDecimal("2.50"), "TRY",
                FineStatus.UNPAID, TODAY.minusDays(20), null));
        fineRepository.save(new Fine("FN-PAID", l2, librarian, 4, new BigDecimal("1.00"), "TRY",
                FineStatus.PAID, TODAY.minusDays(16), TODAY.minusDays(14)));
        fineRepository.save(new Fine("FN-WAIVED", l3, librarian, 5, new BigDecimal("1.25"), "TRY",
                FineStatus.WAIVED, TODAY.minusDays(10), TODAY.minusDays(9)));

        MemberAccountView view = memberAccountService.loadByMemberId("SYN-STU-1004");

        assertThat(view.fines())
                .extracting(MemberAccountView.FineRow::status)
                .containsExactlyInAnyOrder(FineStatus.UNPAID, FineStatus.PAID, FineStatus.WAIVED);
        assertThat(view.unpaidFineCount()).isEqualTo(1);
        assertThat(view.unpaidFineTotal()).isEqualByComparingTo("2.50");
        assertThat(view.eligibleToBorrow()).isFalse();
        assertThat(view.circulationBlocks()).anyMatch(msg -> msg.contains("BR-010"));
    }

    @Test
    @DisplayName("Option B: read-only reservations order READY holds before WAITING queue entries")
    void reservationsListReadyBeforeWaiting() {
        Member member = saveMember("SYN-STU-1005", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book waitingBook = saveBook("9780000000008", "Waiting Book");
        Book readyBook = saveBook("9780000000009", "Ready Book");
        BookCopy readyCopy = saveCopy("BC-5001", readyBook, BookCopyStatus.RESERVED);

        reservationRepository.save(new Reservation("RES-WAIT", member, waitingBook, null, 2,
                ReservationStatus.WAITING, TODAY.minusDays(10), null, null));
        reservationRepository.save(new Reservation("RES-READY", member, readyBook, readyCopy, 1,
                ReservationStatus.READY, TODAY.minusDays(12), TODAY.minusDays(1), TODAY.plusDays(2)));

        MemberAccountView view = memberAccountService.loadByMemberId("SYN-STU-1005");

        assertThat(view.activeReservationCount()).isEqualTo(2);
        assertThat(view.reservations())
                .extracting(MemberAccountView.ReservationRow::reservationId)
                .containsExactly("RES-READY", "RES-WAIT");
        assertThat(view.reservations().get(0).readyCopyBarcode()).isEqualTo("BC-5001");
        assertThat(view.reservations().get(0).readyOn()).isEqualTo(TODAY.minusDays(1));
        assertThat(view.reservations().get(0).holdUntil()).isEqualTo(TODAY.plusDays(2));
        assertThat(view.reservations().get(1).queuePosition()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC-f (BR-011, BR-002): academic staff quota is 7, suspended status and full quota produce circulation blocks")
    void suspendedAndFullQuotaPopulateBlocks() {
        Member academic = saveMember("SYN-STF-1001", MemberType.ACADEMIC_STAFF, MemberStatus.SUSPENDED);
        MemberAccountView view = memberAccountService.loadById(academic.getId());

        assertThat(view.memberType()).isEqualTo(MemberType.ACADEMIC_STAFF);
        assertThat(view.quotaLimit()).isEqualTo(7);
        assertThat(view.suspended()).isTrue();
        assertThat(view.status()).isEqualTo(MemberStatus.SUSPENDED);
        assertThat(view.eligibleToBorrow()).isFalse();
        assertThat(view.circulationBlocks()).anyMatch(msg -> msg.contains("BR-011"));

        Member student = saveMember("SYN-STU-1006", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook("9780000000010", "Quota Book");
        for (int i = 1; i <= 3; i++) {
            BookCopy copy = saveCopy("BC-600" + i, book, BookCopyStatus.LOANED);
            loanRepository.save(new Loan("LN-Q" + i, student, copy,
                    TODAY.minusDays(5), TODAY.plusDays(25), null, LoanStatus.ACTIVE, 0, null, null, null));
        }

        MemberAccountView fullView = memberAccountService.loadByMemberId("SYN-STU-1006");
        assertThat(fullView.activeLoanCount()).isEqualTo(3);
        assertThat(fullView.eligibleToBorrow()).isFalse();
        assertThat(fullView.circulationBlocks()).anyMatch(msg -> msg.contains("BR-002"));
    }

    @Test
    @DisplayName("Empty-history active member is eligible to borrow with zero unpaid total")
    void emptyMemberIsEligibleWithZeroTotals() {
        saveMember("SYN-ADM-1001", MemberType.ADMINISTRATIVE_STAFF, MemberStatus.ACTIVE);

        MemberAccountView view = memberAccountService.loadByMemberId("SYN-ADM-1001");

        assertThat(view.quotaLimit()).isEqualTo(3);
        assertThat(view.activeLoans()).isEmpty();
        assertThat(view.loanHistory()).isEmpty();
        assertThat(view.activeCooldowns()).isEmpty();
        assertThat(view.fines()).isEmpty();
        assertThat(view.reservations()).isEmpty();
        assertThat(view.unpaidFineTotal()).isEqualByComparingTo("0.00");
        assertThat(view.eligibleToBorrow()).isTrue();
        assertThat(view.circulationBlocks()).isEmpty();
    }

    @Test
    @DisplayName("Unknown member ID or PK throws MemberNotFoundException")
    void unknownMemberThrowsNotFound() {
        assertThatThrownBy(() -> memberAccountService.loadByMemberId("SYN-STU-9999"))
                .isInstanceOf(MemberNotFoundException.class);
        assertThatThrownBy(() -> memberAccountService.loadById(999999L))
                .isInstanceOf(MemberNotFoundException.class);
        assertThatThrownBy(() -> memberAccountService.loadByMemberId(null))
                .isInstanceOf(MemberNotFoundException.class);
        assertThatThrownBy(() -> memberAccountService.loadById(null))
                .isInstanceOf(MemberNotFoundException.class);
    }
}
