/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Service integration tests covering all LMS-007 eligibility, quota, cooldown, referenceOnly, loanId, and rollback rules.
 */
package edu.adu.lms.circulation;

import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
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
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

@SpringBootTest(properties = {
        "lms.seed.enabled=false",
        "lms.auth.demo.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_checkout_service_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class CheckoutServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);
    private static final AtomicInteger SEQ = new AtomicInteger(1);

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

    @MockitoSpyBean
    private CopyLifecycleService copyLifecycleService;

    @BeforeEach
    void cleanDatabase() {
        reset(copyLifecycleService);
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        bookCopyRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
    }

    private Member saveMember(String memberId, MemberType type, MemberStatus status) {
        return memberRepository.saveAndFlush(new Member(
                memberId,
                "Test",
                "Member",
                memberId.toLowerCase() + "@synthetic.lms.local",
                type,
                status,
                "Computer Engineering",
                TODAY.minusDays(60)
        ));
    }

    private Book saveBook(String isbn13, String title, boolean referenceOnly) {
        return bookRepository.saveAndFlush(new Book(
                isbn13,
                title,
                null,
                List.of("Synthetic Author"),
                "ADU Press",
                2024,
                "Computer Science",
                List.of("Software Engineering"),
                320,
                null,
                null,
                null,
                referenceOnly
        ));
    }

    private BookCopy saveCopy(Book book, String barcode, BookCopyStatus status) {
        return bookCopyRepository.saveAndFlush(new BookCopy(barcode, book, status));
    }

    private Loan saveLoan(
            String loanId,
            Member member,
            BookCopy copy,
            LocalDate checkoutDate,
            LocalDate dueDate,
            LocalDate returnDate,
            LoanStatus status,
            int renewalCount
    ) {
        return loanRepository.saveAndFlush(new Loan(
                loanId,
                member,
                copy,
                checkoutDate,
                dueDate,
                returnDate,
                status,
                renewalCount,
                renewalCount > 0 ? checkoutDate.plusDays(15) : null,
                status == LoanStatus.LOST ? dueDate.plusDays(5) : null,
                null
        ));
    }

    private String nextBarcode() {
        return String.format("LMS-COPY-%04d", 5000 + SEQ.getAndIncrement());
    }

    private String nextIsbn() {
        return String.format("9780000%06d", SEQ.getAndIncrement());
    }

    @Test
    @DisplayName("AC-g: Happy path creates ACTIVE loan with 30-day due date, transitions copy to LOANED, and leaves optional fields null")
    void happyPathCreatesActiveLoanAndTransitionsCopy() {
        Member student = saveMember("SYN-STU-0001", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook("9780132350884", "Clean Code", false);
        Book book2 = saveBook(nextIsbn(), "Clean Architecture", false);
        BookCopy copy1 = saveCopy(book, "LMS-COPY-1001", BookCopyStatus.AVAILABLE);
        BookCopy copy2 = saveCopy(book2, "LMS-COPY-1002", BookCopyStatus.AVAILABLE);

        CheckoutResult first = checkoutService.checkout(student.getMemberId(), copy1.getBarcode());
        assertThat(first.loanId()).matches("^LOAN-\\d{4,}$");
        assertThat(first.memberId()).isEqualTo("SYN-STU-0001");
        assertThat(first.copyBarcode()).isEqualTo("LMS-COPY-1001");
        assertThat(first.bookTitle()).isEqualTo("Clean Code");
        assertThat(first.checkoutDate()).isEqualTo(TODAY);
        assertThat(first.dueDate()).isEqualTo(TODAY.plusDays(30));

        Loan saved = loanRepository.findByLoanId(first.loanId()).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(saved.getReturnDate()).isNull();
        assertThat(saved.getRenewalCount()).isZero();
        assertThat(saved.getRenewedOn()).isNull();
        assertThat(saved.getLostReportedOn()).isNull();
        assertThat(saved.getAppraisedValue()).isNull();
        assertThat(saved.getActiveCopyBarcode()).isEqualTo("LMS-COPY-1001");
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-1001").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.LOANED);

        // Second distinct title is allowed (same-ISBN duplicate active loan is blocked per UC-05 / REV-S3-007)
        CheckoutResult second = checkoutService.checkout("  syn-stu-0001  ", "  lms-copy-1002  ");
        assertThat(second.loanId()).isNotEqualTo(first.loanId()).matches("^LOAN-\\d{4,}$");
        assertThat(bookCopyRepository.findByBarcode(copy2.getBarcode()).orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.LOANED);
    }

    @Test
    @DisplayName("Loan ID generation uses max numeric suffix independent of insert order and supports >= 10000")
    void loanIdUsesMaxNumericSuffix() {
        Member student = saveMember("SYN-STU-0010", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook(nextIsbn(), "Algorithms", false);
        BookCopy returnedHigh = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);
        BookCopy returnedLow = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);
        BookCopy targetCopy = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);

        // Insert higher suffix first, lower suffix second
        saveLoan("LOAN-0164", student, returnedHigh, TODAY.minusDays(80), TODAY.minusDays(50), TODAY.minusDays(45), LoanStatus.RETURNED, 0);
        saveLoan("LOAN-0010", student, returnedLow, TODAY.minusDays(90), TODAY.minusDays(60), TODAY.minusDays(55), LoanStatus.RETURNED, 0);

        CheckoutResult next = checkoutService.checkout(student.getMemberId(), targetCopy.getBarcode());
        assertThat(next.loanId()).isEqualTo("LOAN-0165");

        BookCopy returned9999 = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);
        BookCopy target10000 = saveCopy(saveBook(nextIsbn(), "Algorithms 2", false), nextBarcode(), BookCopyStatus.AVAILABLE);
        saveLoan("LOAN-9999", student, returned9999, TODAY.minusDays(100), TODAY.minusDays(70), TODAY.minusDays(65), LoanStatus.RETURNED, 0);

        CheckoutResult overflowSafe = checkoutService.checkout(student.getMemberId(), target10000.getBarcode());
        assertThat(overflowSafe.loanId()).isEqualTo("LOAN-10000");
    }

    @Test
    @DisplayName("AC-b: STUDENT quota allows 3rd loan and rejects 4th")
    void studentQuotaBoundary() {
        Member student = saveMember("SYN-STU-0020", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook(nextIsbn(), "Design Patterns", false);

        for (int i = 1; i <= 2; i++) {
            BookCopy copy = saveCopy(book, nextBarcode(), BookCopyStatus.LOANED);
            saveLoan(String.format("LOAN-%04d", i), student, copy, TODAY.minusDays(5), TODAY.plusDays(25), null, LoanStatus.ACTIVE, 0);
        }
        // Returned loan must not count toward quota
        BookCopy returnedCopy = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);
        saveLoan("LOAN-0099", student, returnedCopy, TODAY.minusDays(60), TODAY.minusDays(30), TODAY.minusDays(35), LoanStatus.RETURNED, 0);

        BookCopy thirdCopy = saveCopy(saveBook(nextIsbn(), "Design Patterns 2", false), nextBarcode(), BookCopyStatus.AVAILABLE);
        BookCopy fourthCopy = saveCopy(saveBook(nextIsbn(), "Design Patterns 3", false), nextBarcode(), BookCopyStatus.AVAILABLE);

        CheckoutResult third = checkoutService.checkout(student.getMemberId(), thirdCopy.getBarcode());
        assertThat(third.loanId()).matches("^LOAN-\\d{4,}$");

        assertThatThrownBy(() -> checkoutService.checkout(student.getMemberId(), fourthCopy.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class)
                .satisfies(ex -> {
                    CheckoutRejectedException cre = (CheckoutRejectedException) ex;
                    assertThat(cre.getViolations())
                            .extracting(CheckoutViolation::code)
                            .containsExactly(CheckoutViolationCode.QUOTA_EXCEEDED);
                });
        assertThat(bookCopyRepository.findByBarcode(fourthCopy.getBarcode()).orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
    }

    @Test
    @DisplayName("AC-b: ADMINISTRATIVE_STAFF quota allows 3rd loan and rejects 4th")
    void administrativeStaffQuotaBoundary() {
        Member admin = saveMember("SYN-ADM-0020", MemberType.ADMINISTRATIVE_STAFF, MemberStatus.ACTIVE);
        Book book = saveBook(nextIsbn(), "Office Systems", false);

        for (int i = 1; i <= 2; i++) {
            BookCopy copy = saveCopy(book, nextBarcode(), BookCopyStatus.LOANED);
            saveLoan(String.format("LOAN-%04d", i), admin, copy, TODAY.minusDays(5), TODAY.plusDays(25), null, LoanStatus.ACTIVE, 0);
        }

        BookCopy thirdCopy = saveCopy(saveBook(nextIsbn(), "Office Systems 2", false), nextBarcode(), BookCopyStatus.AVAILABLE);
        BookCopy fourthCopy = saveCopy(saveBook(nextIsbn(), "Office Systems 3", false), nextBarcode(), BookCopyStatus.AVAILABLE);

        assertThat(checkoutService.checkout(admin.getMemberId(), thirdCopy.getBarcode()).dueDate())
                .isEqualTo(TODAY.plusDays(30));

        assertThatThrownBy(() -> checkoutService.checkout(admin.getMemberId(), fourthCopy.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class)
                .satisfies(ex -> assertThat(((CheckoutRejectedException) ex).getViolations())
                        .extracting(CheckoutViolation::code)
                        .containsExactly(CheckoutViolationCode.QUOTA_EXCEEDED));
    }

    @Test
    @DisplayName("AC-b: ACADEMIC_STAFF quota allows 7th loan and rejects 8th")
    void academicStaffQuotaBoundary() {
        Member faculty = saveMember("SYN-STF-0020", MemberType.ACADEMIC_STAFF, MemberStatus.ACTIVE);
        Book book = saveBook(nextIsbn(), "Compiler Design", false);

        for (int i = 1; i <= 6; i++) {
            BookCopy copy = saveCopy(book, nextBarcode(), BookCopyStatus.LOANED);
            saveLoan(String.format("LOAN-%04d", i), faculty, copy, TODAY.minusDays(5), TODAY.plusDays(25), null, LoanStatus.ACTIVE, 0);
        }

        BookCopy seventhCopy = saveCopy(saveBook(nextIsbn(), "Compiler Design 2", false), nextBarcode(), BookCopyStatus.AVAILABLE);
        BookCopy eighthCopy = saveCopy(saveBook(nextIsbn(), "Compiler Design 3", false), nextBarcode(), BookCopyStatus.AVAILABLE);

        assertThat(checkoutService.checkout(faculty.getMemberId(), seventhCopy.getBarcode()).dueDate())
                .isEqualTo(TODAY.plusDays(30));

        assertThatThrownBy(() -> checkoutService.checkout(faculty.getMemberId(), eighthCopy.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class)
                .satisfies(ex -> assertThat(((CheckoutRejectedException) ex).getViolations())
                        .extracting(CheckoutViolation::code)
                        .containsExactly(CheckoutViolationCode.QUOTA_EXCEEDED));
    }

    @Test
    @DisplayName("AC-a & ACT-S2-01: SUSPENDED member is blocked using live DB status")
    void suspendedMemberIsBlockedUsingLiveDbStatus() {
        Member student = saveMember("SYN-STU-0030", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook(nextIsbn(), "Operating Systems", false);
        BookCopy copy = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);

        assertThat(checkoutService.evaluate(student.getMemberId(), copy.getBarcode()).isEligible()).isTrue();

        student.setStatus(MemberStatus.SUSPENDED);
        memberRepository.saveAndFlush(student);

        assertThatThrownBy(() -> checkoutService.checkout(student.getMemberId(), copy.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class)
                .satisfies(ex -> assertThat(((CheckoutRejectedException) ex).getViolations())
                        .extracting(CheckoutViolation::code)
                        .containsExactly(CheckoutViolationCode.MEMBER_SUSPENDED));
    }

    @Test
    @DisplayName("AC-c & BR-007: Overdue active loan (dueDate < today) blocks checkout; dueDate == today is allowed")
    void overdueBoundary() {
        Member studentDueToday = saveMember("SYN-STU-0040", MemberType.STUDENT, MemberStatus.ACTIVE);
        Member studentOverdue = saveMember("SYN-STU-0041", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook(nextIsbn(), "Databases", false);

        BookCopy dueTodayCopy = saveCopy(book, nextBarcode(), BookCopyStatus.LOANED);
        saveLoan("LOAN-0001", studentDueToday, dueTodayCopy, TODAY.minusDays(30), TODAY, null, LoanStatus.ACTIVE, 0);
        BookCopy nextCopy1 = saveCopy(saveBook(nextIsbn(), "Databases 2", false), nextBarcode(), BookCopyStatus.AVAILABLE);
        assertThat(checkoutService.checkout(studentDueToday.getMemberId(), nextCopy1.getBarcode()).loanId())
                .matches("^LOAN-\\d{4,}$");

        BookCopy overdueCopy = saveCopy(book, nextBarcode(), BookCopyStatus.LOANED);
        saveLoan("LOAN-0003", studentOverdue, overdueCopy, TODAY.minusDays(31), TODAY.minusDays(1), null, LoanStatus.ACTIVE, 0);
        BookCopy nextCopy2 = saveCopy(saveBook(nextIsbn(), "Databases 3", false), nextBarcode(), BookCopyStatus.AVAILABLE);
        assertThatThrownBy(() -> checkoutService.checkout(studentOverdue.getMemberId(), nextCopy2.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class)
                .satisfies(ex -> assertThat(((CheckoutRejectedException) ex).getViolations())
                        .extracting(CheckoutViolation::code)
                        .containsExactly(CheckoutViolationCode.OVERDUE_LOAN));
    }

    @Test
    @DisplayName("AC-c: Returned overdue loan does not block; only UNPAID fines > 0.00 block")
    void fineBlockRules() {
        Member clean = saveMember("SYN-STU-0050", MemberType.STUDENT, MemberStatus.ACTIVE);
        Member indebted = saveMember("SYN-STU-0051", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook(nextIsbn(), "Computer Networks", false);

        BookCopy copy1 = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);
        BookCopy copy2 = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);
        BookCopy copy3 = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);
        Loan paidLoan = saveLoan("LOAN-0001", clean, copy1, TODAY.minusDays(60), TODAY.minusDays(30), TODAY.minusDays(25), LoanStatus.RETURNED, 0);
        Loan waivedLoan = saveLoan("LOAN-0002", clean, copy2, TODAY.minusDays(50), TODAY.minusDays(20), TODAY.minusDays(18), LoanStatus.RETURNED, 0);
        Loan zeroLoan = saveLoan("LOAN-0003", clean, copy3, TODAY.minusDays(40), TODAY.minusDays(10), TODAY.minusDays(10), LoanStatus.RETURNED, 0);
        fineRepository.saveAndFlush(new Fine("FINE-0001", paidLoan, null, 5, new BigDecimal("1.25"), "TRY", FineStatus.PAID, TODAY.minusDays(25), TODAY.minusDays(20)));
        fineRepository.saveAndFlush(new Fine("FINE-0002", waivedLoan, null, 2, new BigDecimal("0.50"), "TRY", FineStatus.WAIVED, TODAY.minusDays(18), TODAY.minusDays(15)));
        fineRepository.saveAndFlush(new Fine("FINE-0003", zeroLoan, null, 0, new BigDecimal("0.00"), "TRY", FineStatus.UNPAID, TODAY.minusDays(10), null));

        BookCopy cleanTarget = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);
        assertThat(checkoutService.checkout(clean.getMemberId(), cleanTarget.getBarcode()).loanId()).matches("^LOAN-\\d{4,}$");

        BookCopy copy4 = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);
        Loan unpaidLoan = saveLoan("LOAN-0005", indebted, copy4, TODAY.minusDays(40), TODAY.minusDays(10), TODAY.minusDays(9), LoanStatus.RETURNED, 0);
        fineRepository.saveAndFlush(new Fine("FINE-0004", unpaidLoan, null, 1, new BigDecimal("0.25"), "TRY", FineStatus.UNPAID, TODAY.minusDays(9), null));

        BookCopy indebtedTarget = saveCopy(book, nextBarcode(), BookCopyStatus.AVAILABLE);
        assertThatThrownBy(() -> checkoutService.checkout(indebted.getMemberId(), indebtedTarget.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class)
                .satisfies(ex -> assertThat(((CheckoutRejectedException) ex).getViolations())
                        .extracting(CheckoutViolation::code)
                        .containsExactly(CheckoutViolationCode.UNPAID_FINE));
    }

    @Test
    @DisplayName("AC-d: Cooldown blocks renewed RETURNED loan for same member & isbn13 before day 30, allows on day 30")
    void cooldownBoundaries() {
        Member member = saveMember("SYN-STU-0060", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book titleA = saveBook("9780134685991", "Effective Java", false);
        Book titleB = saveBook("9780596007126", "Head First Design Patterns", false);

        BookCopy oldCopy = saveCopy(titleA, nextBarcode(), BookCopyStatus.AVAILABLE);
        // Earlier renewed return (day 45 ago) + latest renewed return (day 29 ago)
        saveLoan("LOAN-0001", member, oldCopy, TODAY.minusDays(110), TODAY.minusDays(50), TODAY.minusDays(45), LoanStatus.RETURNED, 1);
        saveLoan("LOAN-0002", member, oldCopy, TODAY.minusDays(90), TODAY.minusDays(30), TODAY.minusDays(29), LoanStatus.RETURNED, 1);

        // Day 29 -> rejected with first allowed date (TODAY + 1)
        LocalDate expectedAllowed = TODAY.plusDays(1);
        assertThatThrownBy(() -> checkoutService.checkout(member.getMemberId(), oldCopy.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class)
                .hasMessageContaining(expectedAllowed.toString())
                .satisfies(ex -> assertThat(((CheckoutRejectedException) ex).getViolations())
                        .extracting(CheckoutViolation::code)
                        .containsExactly(CheckoutViolationCode.COOLDOWN_ACTIVE));

        // Different ISBN -> allowed
        BookCopy otherTitleCopy = saveCopy(titleB, nextBarcode(), BookCopyStatus.AVAILABLE);
        assertThat(checkoutService.checkout(member.getMemberId(), otherTitleCopy.getBarcode()).loanId()).matches("^LOAN-\\d{4,}$");

        // Different member -> allowed
        Member otherMember = saveMember("SYN-STU-0061", MemberType.STUDENT, MemberStatus.ACTIVE);
        BookCopy anotherCopyOfA = saveCopy(titleA, nextBarcode(), BookCopyStatus.AVAILABLE);
        assertThat(checkoutService.checkout(otherMember.getMemberId(), anotherCopyOfA.getBarcode()).loanId()).matches("^LOAN-\\d{4,}$");

        // Exactly day 30 after returnDate -> allowed
        Member day30Member = saveMember("SYN-STU-0062", MemberType.STUDENT, MemberStatus.ACTIVE);
        BookCopy day30Copy = saveCopy(titleA, nextBarcode(), BookCopyStatus.AVAILABLE);
        saveLoan("LOAN-0005", day30Member, day30Copy, TODAY.minusDays(95), TODAY.minusDays(35), TODAY.minusDays(30), LoanStatus.RETURNED, 1);
        assertThat(checkoutService.checkout(day30Member.getMemberId(), day30Copy.getBarcode()).loanId()).matches("^LOAN-\\d{4,}$");

        // renewalCount == 0 -> no cooldown
        Member nonRenewedMember = saveMember("SYN-STU-0063", MemberType.STUDENT, MemberStatus.ACTIVE);
        BookCopy nonRenewedCopy = saveCopy(titleA, nextBarcode(), BookCopyStatus.AVAILABLE);
        saveLoan("LOAN-0007", nonRenewedMember, nonRenewedCopy, TODAY.minusDays(35), TODAY.minusDays(5), TODAY.minusDays(5), LoanStatus.RETURNED, 0);
        assertThat(checkoutService.checkout(nonRenewedMember.getMemberId(), nonRenewedCopy.getBarcode()).loanId()).matches("^LOAN-\\d{4,}$");

        // LOST renewed loan -> does NOT trigger cooldown
        Member lostMember = saveMember("SYN-STU-0064", MemberType.STUDENT, MemberStatus.ACTIVE);
        BookCopy lostCopy = saveCopy(titleA, nextBarcode(), BookCopyStatus.LOST);
        saveLoan("LOAN-0009", lostMember, lostCopy, TODAY.minusDays(80), TODAY.minusDays(20), TODAY.minusDays(10), LoanStatus.LOST, 1);
        BookCopy freshCopy = saveCopy(titleA, nextBarcode(), BookCopyStatus.AVAILABLE);
        assertThat(checkoutService.checkout(lostMember.getMemberId(), freshCopy.getBarcode()).loanId()).matches("^LOAN-\\d{4,}$");
    }

    @Test
    @DisplayName("AC-e: referenceOnly book is rejected with 'reference work, not for loan'")
    void referenceOnlyBookIsRejected() {
        Member member = saveMember("SYN-STU-0070", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book refBook = saveBook("9780824722876", "Encyclopedia of Computer Science", true);
        BookCopy refCopy = saveCopy(refBook, nextBarcode(), BookCopyStatus.AVAILABLE);

        assertThatThrownBy(() -> checkoutService.checkout(member.getMemberId(), refCopy.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class)
                .hasMessageContaining("reference work, not for loan")
                .satisfies(ex -> assertThat(((CheckoutRejectedException) ex).getViolations())
                        .extracting(CheckoutViolation::code)
                        .containsExactly(CheckoutViolationCode.REFERENCE_ONLY));
    }

    @ParameterizedTest
    @EnumSource(value = BookCopyStatus.class, names = {"LOANED", "MAINTENANCE", "LOST", "RESERVED"})
    @DisplayName("AC-f: Non-AVAILABLE copy statuses including RESERVED are rejected")
    void nonAvailableCopyStatusesAreRejected(BookCopyStatus status) {
        Member member = saveMember("SYN-STU-0080", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook(nextIsbn(), "Distributed Systems", false);
        BookCopy copy = saveCopy(book, nextBarcode(), status);

        assertThatThrownBy(() -> checkoutService.checkout(member.getMemberId(), copy.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class)
                .satisfies(ex -> {
                    CheckoutRejectedException cre = (CheckoutRejectedException) ex;
                    assertThat(cre.getViolations())
                            .extracting(CheckoutViolation::code)
                            .contains(CheckoutViolationCode.COPY_NOT_AVAILABLE);
                    if (status == BookCopyStatus.RESERVED) {
                        assertThat(cre.getMessage()).containsIgnoringCase("reserved");
                    }
                });
    }

    @Test
    @DisplayName("Multi-violation evaluation collects all violations without short-circuiting")
    void multiViolationCollectsAllViolations() {
        Member member = saveMember("SYN-STU-0090", MemberType.STUDENT, MemberStatus.SUSPENDED);
        Book refBook = saveBook("9781560917540", "Dictionary of Engineering", true);
        BookCopy maintRefCopy = saveCopy(refBook, nextBarcode(), BookCopyStatus.MAINTENANCE);

        Book otherBook = saveBook(nextIsbn(), "Other Book", false);
        BookCopy overdueCopy = saveCopy(otherBook, nextBarcode(), BookCopyStatus.LOANED);
        Loan overdueLoan = saveLoan("LOAN-0001", member, overdueCopy, TODAY.minusDays(40), TODAY.minusDays(10), null, LoanStatus.ACTIVE, 0);
        fineRepository.saveAndFlush(new Fine("FINE-0001", overdueLoan, null, 10, new BigDecimal("2.50"), "TRY", FineStatus.UNPAID, TODAY, null));

        // Renewed return inside cooldown for the same reference book ISBN
        saveLoan("LOAN-0002", member, maintRefCopy, TODAY.minusDays(70), TODAY.minusDays(10), TODAY.minusDays(5), LoanStatus.RETURNED, 1);

        long beforeCount = loanRepository.count();
        assertThatThrownBy(() -> checkoutService.checkout(member.getMemberId(), maintRefCopy.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class)
                .satisfies(ex -> assertThat(((CheckoutRejectedException) ex).getViolations())
                        .extracting(CheckoutViolation::code)
                        .containsExactlyInAnyOrder(
                                CheckoutViolationCode.MEMBER_SUSPENDED,
                                CheckoutViolationCode.OVERDUE_LOAN,
                                CheckoutViolationCode.UNPAID_FINE,
                                CheckoutViolationCode.REFERENCE_ONLY,
                                CheckoutViolationCode.COPY_NOT_AVAILABLE,
                                CheckoutViolationCode.COOLDOWN_ACTIVE
                        ));
        assertThat(loanRepository.count()).isEqualTo(beforeCount);
    }

    @Test
    @DisplayName("Unknown member and unknown copy are reported cleanly")
    void unknownMemberAndCopyAreReported() {
        EligibilityReport report = checkoutService.evaluate("SYN-XXX-9999", "LMS-COPY-9999");
        assertThat(report.isEligible()).isFalse();
        assertThat(report.getViolations())
                .extracting(CheckoutViolation::code)
                .containsExactlyInAnyOrder(
                        CheckoutViolationCode.MEMBER_NOT_FOUND,
                        CheckoutViolationCode.COPY_NOT_FOUND
                );
    }

    @Test
    @DisplayName("AC-g & NFR-003: Transaction rolls back completely when copy status transition fails")
    void checkoutRollsBackOnCopyTransitionFailure() {
        Member member = saveMember("SYN-STU-0095", MemberType.STUDENT, MemberStatus.ACTIVE);
        Book book = saveBook(nextIsbn(), "Refactoring", false);
        BookCopy copy = saveCopy(book, "LMS-COPY-9501", BookCopyStatus.AVAILABLE);

        doThrow(new RuntimeException("Simulated transition failure"))
                .when(copyLifecycleService)
                .changeStatus(eq("LMS-COPY-9501"), eq(BookCopyStatus.LOANED));

        long beforeCount = loanRepository.count();
        assertThatThrownBy(() -> checkoutService.checkout(member.getMemberId(), copy.getBarcode()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Simulated transition failure");

        assertThat(loanRepository.count()).isEqualTo(beforeCount);
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-9501").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
    }
}
