/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Boot integration tests for OverdueFineService queries, idempotent sync, single-fine invariant, and ledger KPIs (LMS-009).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Librarian;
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
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "lms.seed.enabled=false",
        "lms.auth.demo.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_overdue_fine_service_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class OverdueFineServiceTest {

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
    private OverdueFineService overdueFineService;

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
    private LibrarianRepository librarianRepository;

    @BeforeEach
    void cleanDatabase() {
        fineRepository.deleteAll();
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

    private Loan saveLoan(
            String loanId, Member member, BookCopy copy,
            LocalDate dueDate, LocalDate returnDate, LocalDate lostReportedOn, LoanStatus status
    ) {
        return loanRepository.saveAndFlush(new Loan(
                loanId, member, copy, dueDate.minusDays(30), dueDate, returnDate,
                status, 0, null, lostReportedOn, null
        ));
    }

    private Librarian saveLibrarian(String username) {
        return librarianRepository.saveAndFlush(
                new Librarian(username, "Test Librarian", username + "@synthetic.lms.local")
        );
    }

    @Test
    @DisplayName("ACTIVE loan due TODAY is not overdue and assess creates no Fine")
    void activeLoanDueTodayIsNotOverdue() {
        Member m = saveMember("SYN-STU-1001");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c = saveCopy(b, "LMS-COPY-1001", BookCopyStatus.LOANED);
        Loan loan = saveLoan("LOAN-1001", m, c, TODAY, null, null, LoanStatus.ACTIVE);

        FineAssessment preview = overdueFineService.preview(loan);
        Optional<Fine> assessed = overdueFineService.assess(loan, TODAY);

        assertThat(preview.overdue()).isFalse();
        assertThat(preview.overdueDays()).isZero();
        assertThat(preview.amount()).isEqualByComparingTo("0.00");
        assertThat(overdueFineService.listOverdueActive()).isEmpty();
        assertThat(assessed).isEmpty();
        assertThat(fineRepository.count()).isZero();
    }

    @Test
    @DisplayName("ACTIVE loan overdue by 1 day creates FINE-0048 after existing FINE-0047")
    void assessCreatesNextFineIdUsingMaxPlusOne() {
        Member m = saveMember("SYN-STU-1002");
        Book b1 = saveBook("9780132350884", "Clean Code");
        Book b2 = saveBook("9780201633610", "Design Patterns");
        BookCopy c1 = saveCopy(b1, "LMS-COPY-1001", BookCopyStatus.AVAILABLE);
        BookCopy c2 = saveCopy(b2, "LMS-COPY-1002", BookCopyStatus.LOANED);

        Loan oldLoan = saveLoan("LOAN-0001", m, c1, TODAY.minusDays(10), TODAY.minusDays(8), null, LoanStatus.RETURNED);
        Librarian lib = saveLibrarian("syn-lib-0001");
        fineRepository.saveAndFlush(new Fine(
                "FINE-0047", oldLoan, lib, 2, new BigDecimal("0.50"), "TRY",
                FineStatus.PAID, TODAY.minusDays(8), TODAY.minusDays(7)
        ));

        Loan overdueLoan = saveLoan("LOAN-0002", m, c2, TODAY.minusDays(1), null, null, LoanStatus.ACTIVE);

        Optional<Fine> created = overdueFineService.assess(overdueLoan, TODAY);

        assertThat(created).isPresent();
        Fine fine = created.get();
        assertThat(fine.getFineId()).isEqualTo("FINE-0048");
        assertThat(fine.getOverdueDays()).isEqualTo(1);
        assertThat(fine.getAmount()).isEqualByComparingTo("0.25");
        assertThat(fine.getCurrency()).isEqualTo("TRY");
        assertThat(fine.getStatus()).isEqualTo(FineStatus.UNPAID);
        assertThat(fine.getAssessedOn()).isEqualTo(TODAY);
        assertThat(fine.getSettledOn()).isNull();
    }

    @Test
    @DisplayName("listOverdueActive returns only ACTIVE loans strictly past dueDate")
    void listOverdueActiveExcludesNonOverdueReturnedAndLost() {
        Member m = saveMember("SYN-STU-1003");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c1 = saveCopy(b, "LMS-COPY-1001", BookCopyStatus.LOANED);
        BookCopy c2 = saveCopy(b, "LMS-COPY-1002", BookCopyStatus.LOANED);
        BookCopy c3 = saveCopy(b, "LMS-COPY-1003", BookCopyStatus.AVAILABLE);
        BookCopy c4 = saveCopy(b, "LMS-COPY-1004", BookCopyStatus.LOST);

        saveLoan("LOAN-1", m, c1, TODAY.minusDays(5), null, null, LoanStatus.ACTIVE);
        saveLoan("LOAN-2", m, c2, TODAY, null, null, LoanStatus.ACTIVE);
        saveLoan("LOAN-3", m, c3, TODAY.minusDays(12), TODAY.minusDays(2), null, LoanStatus.RETURNED);
        saveLoan("LOAN-4", m, c4, TODAY.minusDays(20), null, TODAY.minusDays(10), LoanStatus.LOST);

        List<OverdueLoanView> list = overdueFineService.listOverdueActive();

        assertThat(list).hasSize(1);
        assertThat(list.get(0).loanId()).isEqualTo("LOAN-1");
        assertThat(list.get(0).overdueDays()).isEqualTo(5);
        assertThat(list.get(0).accruedAmount()).isEqualByComparingTo("1.25");
        assertThat(list.get(0).syncNeeded()).isTrue();
    }

    @Test
    @DisplayName("AC-e (BR-010): recalculating existing UNPAID fine updates same fineId without duplicates")
    void recalculationUpdatesExistingUnpaidInPlace() {
        Member m = saveMember("SYN-STU-1004");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c = saveCopy(b, "LMS-COPY-1001", BookCopyStatus.LOANED);
        Loan loan = saveLoan("LOAN-1004", m, c, TODAY.minusDays(10), null, null, LoanStatus.ACTIVE);

        fineRepository.saveAndFlush(new Fine(
                "FINE-0033", loan, null, 3, new BigDecimal("0.75"), "TRY",
                FineStatus.UNPAID, TODAY.minusDays(7), null
        ));

        Optional<Fine> updated = overdueFineService.assess(loan, TODAY);

        assertThat(updated).isPresent();
        assertThat(fineRepository.count()).isEqualTo(1);
        assertThat(updated.get().getFineId()).isEqualTo("FINE-0033");
        assertThat(updated.get().getOverdueDays()).isEqualTo(10);
        assertThat(updated.get().getAmount()).isEqualByComparingTo("2.50");
        assertThat(updated.get().getAssessedOn()).isEqualTo(TODAY);
    }

    @Test
    @DisplayName("syncActiveOverdue is idempotent across repeated invocations")
    void syncIsIdempotent() {
        Member m = saveMember("SYN-STU-1005");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c1 = saveCopy(b, "LMS-COPY-1001", BookCopyStatus.LOANED);
        BookCopy c2 = saveCopy(b, "LMS-COPY-1002", BookCopyStatus.LOANED);

        Loan stale = saveLoan("LOAN-1", m, c1, TODAY.minusDays(6), null, null, LoanStatus.ACTIVE);
        fineRepository.saveAndFlush(new Fine(
                "FINE-0010", stale, null, 2, new BigDecimal("0.50"), "TRY",
                FineStatus.UNPAID, TODAY.minusDays(4), null
        ));
        saveLoan("LOAN-2", m, c2, TODAY.minusDays(3), null, null, LoanStatus.ACTIVE);

        FineSyncResult first = overdueFineService.syncActiveOverdue();
        long countAfterFirst = fineRepository.count();
        FineSyncResult second = overdueFineService.syncActiveOverdue();

        assertThat(first.created()).isEqualTo(1);
        assertThat(first.updated()).isEqualTo(1);
        assertThat(first.unchanged()).isZero();
        assertThat(countAfterFirst).isEqualTo(2);

        assertThat(second.created()).isZero();
        assertThat(second.updated()).isZero();
        assertThat(second.unchanged()).isEqualTo(2);
        assertThat(fineRepository.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("PAID, WAIVED, and LOST loans are never modified by assess or syncActiveOverdue")
    void paidWaivedAndLostLoansAreProtected() {
        Member m = saveMember("SYN-STU-1006");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy cPaid = saveCopy(b, "LMS-COPY-1001", BookCopyStatus.LOANED);
        BookCopy cWaived = saveCopy(b, "LMS-COPY-1002", BookCopyStatus.LOANED);
        BookCopy cLost = saveCopy(b, "LMS-COPY-1003", BookCopyStatus.LOST);
        Librarian lib = saveLibrarian("syn-lib-0001");

        Loan paidLoan = saveLoan("LOAN-PAID", m, cPaid, TODAY.minusDays(20), null, null, LoanStatus.ACTIVE);
        Loan waivedLoan = saveLoan("LOAN-WAIVED", m, cWaived, TODAY.minusDays(20), null, null, LoanStatus.ACTIVE);
        Loan lostLoan = saveLoan("LOAN-LOST", m, cLost, TODAY.minusDays(20), null, TODAY.minusDays(15), LoanStatus.LOST);

        fineRepository.saveAndFlush(new Fine(
                "FINE-0001", paidLoan, lib, 2, new BigDecimal("0.50"), "TRY",
                FineStatus.PAID, TODAY.minusDays(18), TODAY.minusDays(17)
        ));
        fineRepository.saveAndFlush(new Fine(
                "FINE-0002", waivedLoan, lib, 3, new BigDecimal("0.75"), "TRY",
                FineStatus.WAIVED, TODAY.minusDays(17), TODAY.minusDays(16)
        ));
        fineRepository.saveAndFlush(new Fine(
                "FINE-0003", lostLoan, null, 5, new BigDecimal("1.25"), "TRY",
                FineStatus.UNPAID, TODAY.minusDays(15), null
        ));

        FineSyncResult sync = overdueFineService.syncActiveOverdue();
        FineAssessment lostPreview = overdueFineService.preview(lostLoan);

        assertThat(sync.created()).isZero();
        assertThat(sync.updated()).isZero();
        assertThat(sync.skippedSettled()).isEqualTo(2);
        assertThat(fineRepository.findByFineId("FINE-0001").orElseThrow().getAmount()).isEqualByComparingTo("0.50");
        assertThat(fineRepository.findByFineId("FINE-0002").orElseThrow().getAmount()).isEqualByComparingTo("0.75");
        assertThat(fineRepository.findByFineId("FINE-0003").orElseThrow().getAmount()).isEqualByComparingTo("1.25");
        assertThat(lostPreview.overdueDays()).isEqualTo(5);
        assertThat(lostPreview.amount()).isEqualByComparingTo("1.25");
    }

    @Test
    @DisplayName("RETURNED loans use returnDate rather than today for preview and assess")
    void returnedLoansUseReturnDate() {
        Member m = saveMember("SYN-STU-1007");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy cOnTime = saveCopy(b, "LMS-COPY-1001", BookCopyStatus.AVAILABLE);
        BookCopy cLate = saveCopy(b, "LMS-COPY-1002", BookCopyStatus.AVAILABLE);

        Loan onTime = saveLoan("LOAN-ON-TIME", m, cOnTime, TODAY.minusDays(30), TODAY.minusDays(30), null, LoanStatus.RETURNED);
        Loan late = saveLoan("LOAN-LATE", m, cLate, TODAY.minusDays(30), TODAY.minusDays(26), null, LoanStatus.RETURNED);

        assertThat(overdueFineService.preview(onTime).overdueDays()).isZero();
        assertThat(overdueFineService.assess(onTime, TODAY)).isEmpty();

        FineAssessment latePreview = overdueFineService.preview(late);
        assertThat(latePreview.overdueDays()).isEqualTo(4);
        assertThat(latePreview.amount()).isEqualByComparingTo("1.00");
        assertThat(overdueFineService.assess(late, TODAY).orElseThrow().getAmount()).isEqualByComparingTo("1.00");
    }

    @Test
    @DisplayName("ledger computes dynamic KPI totals without mutating database on read")
    void ledgerComputesLiveKpisWithoutPersisting() {
        Member m = saveMember("SYN-STU-1008");
        Book b = saveBook("9780132350884", "Clean Code");
        BookCopy c1 = saveCopy(b, "LMS-COPY-1001", BookCopyStatus.LOANED);
        BookCopy c2 = saveCopy(b, "LMS-COPY-1002", BookCopyStatus.LOANED);
        BookCopy c3 = saveCopy(b, "LMS-COPY-1003", BookCopyStatus.AVAILABLE);
        BookCopy c4 = saveCopy(b, "LMS-COPY-1004", BookCopyStatus.AVAILABLE);
        Librarian lib = saveLibrarian("syn-lib-0001");

        Loan staleActive = saveLoan("LOAN-1", m, c1, TODAY.minusDays(10), null, null, LoanStatus.ACTIVE);
        saveLoan("LOAN-2", m, c2, TODAY.minusDays(4), null, null, LoanStatus.ACTIVE); // unsynced
        Loan paidLoan = saveLoan("LOAN-3", m, c3, TODAY.minusDays(20), TODAY.minusDays(18), null, LoanStatus.RETURNED);
        Loan waivedLoan = saveLoan("LOAN-4", m, c4, TODAY.minusDays(20), TODAY.minusDays(19), null, LoanStatus.RETURNED);

        fineRepository.saveAndFlush(new Fine(
                "FINE-0001", staleActive, null, 2, new BigDecimal("0.50"), "TRY",
                FineStatus.UNPAID, TODAY.minusDays(8), null
        ));
        fineRepository.saveAndFlush(new Fine(
                "FINE-0002", paidLoan, lib, 2, new BigDecimal("0.50"), "TRY",
                FineStatus.PAID, TODAY.minusDays(18), TODAY.minusDays(17)
        ));
        fineRepository.saveAndFlush(new Fine(
                "FINE-0003", waivedLoan, lib, 1, new BigDecimal("0.25"), "TRY",
                FineStatus.WAIVED, TODAY.minusDays(19), TODAY.minusDays(18)
        ));

        FineLedgerView all = overdueFineService.ledger(null);
        FineLedgerView unpaidOnly = overdueFineService.ledger(FineStatus.UNPAID);

        assertThat(all.activeOverdueCount()).isEqualTo(2);
        assertThat(all.unpaidFineCount()).isEqualTo(1);
        assertThat(all.paidFineCount()).isEqualTo(1);
        assertThat(all.waivedFineCount()).isEqualTo(1);
        assertThat(all.allFineCount()).isEqualTo(3);
        assertThat(all.pendingSyncCount()).isEqualTo(2);
        // Live unpaid accrual: LOAN-1 (10d = 2.50) + unsynced LOAN-2 (4d = 1.00) = 3.50
        assertThat(all.totalUnpaidAmount()).isEqualByComparingTo("3.50");
        assertThat(all.fines()).hasSize(3);
        assertThat(unpaidOnly.fines()).hasSize(1);
        assertThat(unpaidOnly.fines().get(0).liveAccrualDrift()).isTrue();
        assertThat(unpaidOnly.fines().get(0).amount()).isEqualByComparingTo("2.50");

        // Confirm read did not mutate DB
        assertThat(fineRepository.count()).isEqualTo(3);
        assertThat(fineRepository.findByFineId("FINE-0001").orElseThrow().getAmount()).isEqualByComparingTo("0.50");
    }
}
