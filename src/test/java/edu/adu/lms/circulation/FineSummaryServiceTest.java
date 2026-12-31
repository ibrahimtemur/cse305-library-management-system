/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Integration tests for FineSummaryService single-source fine KPI calculations (ACT-S3-02).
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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "lms.seed.enabled=false",
        "lms.auth.demo.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_fine_summary_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class FineSummaryServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedSummaryClock() {
            Instant instant = TODAY.atStartOfDay(ZoneOffset.UTC).toInstant();
            return Clock.fixed(instant, ZoneOffset.UTC);
        }
    }

    @Autowired
    private FineSummaryService fineSummaryService;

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
    void cleanDb() {
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        bookCopyRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        librarianRepository.deleteAll();
    }

    @Test
    @DisplayName("summarizeAll separates persisted UNPAID total from live pendingSyncDelta and excludes PAID/WAIVED")
    void summarizeAllSeparatesPersistedAndPendingDelta() {
        Member m1 = memberRepository.saveAndFlush(new Member(
                "SYN-STU-2001", "Deniz", "Kaya", "syn-stu-2001@synthetic.lms.local",
                MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY.minusDays(120)));
        Member m2 = memberRepository.saveAndFlush(new Member(
                "SYN-STU-2002", "Ece", "Yildiz", "syn-stu-2002@synthetic.lms.local",
                MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY.minusDays(120)));
        Book book = bookRepository.saveAndFlush(new Book(
                "9780134685991", "Effective Java", null, List.of("Joshua Bloch"),
                "Addison-Wesley", 2018, "Software", List.of("Java"), 412, null, null, null, false));
        BookCopy c1 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-2001", book, BookCopyStatus.LOANED));
        BookCopy c2 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-2002", book, BookCopyStatus.LOANED));
        BookCopy c3 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-2003", book, BookCopyStatus.AVAILABLE));
        BookCopy c4 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-2004", book, BookCopyStatus.AVAILABLE));
        Librarian lib = librarianRepository.saveAndFlush(new Librarian(
                "syn-lib-2001", "Lib User", "syn-lib-2001@synthetic.lms.local"));

        // Stale persisted UNPAID: persisted 2d = 0.50, live 10d = 2.50 -> delta +2.00
        Loan staleLoan = loanRepository.saveAndFlush(new Loan(
                "LOAN-2001", m1, c1, TODAY.minusDays(40), TODAY.minusDays(10), null,
                LoanStatus.ACTIVE, 0, null, null, null));
        fineRepository.saveAndFlush(new Fine(
                "FINE-2001", staleLoan, null, 2, new BigDecimal("0.50"), "TRY",
                FineStatus.UNPAID, TODAY.minusDays(8), null));

        // Unsynced active overdue: live 4d = 1.00 -> delta +1.00
        loanRepository.saveAndFlush(new Loan(
                "LOAN-2002", m2, c2, TODAY.minusDays(34), TODAY.minusDays(4), null,
                LoanStatus.ACTIVE, 0, null, null, null));

        // Settled PAID and WAIVED must be excluded from unpaid totals
        Loan paidLoan = loanRepository.saveAndFlush(new Loan(
                "LOAN-2003", m1, c3, TODAY.minusDays(50), TODAY.minusDays(20), TODAY.minusDays(18),
                LoanStatus.RETURNED, 0, null, null, null));
        fineRepository.saveAndFlush(new Fine(
                "FINE-2002", paidLoan, lib, 2, new BigDecimal("0.50"), "TRY",
                FineStatus.PAID, TODAY.minusDays(18), TODAY.minusDays(17)));

        Loan waivedLoan = loanRepository.saveAndFlush(new Loan(
                "LOAN-2004", m1, c4, TODAY.minusDays(50), TODAY.minusDays(20), TODAY.minusDays(16),
                LoanStatus.RETURNED, 0, null, null, null));
        fineRepository.saveAndFlush(new Fine(
                "FINE-2003", waivedLoan, lib, 4, new BigDecimal("1.00"), "TRY",
                FineStatus.WAIVED, TODAY.minusDays(16), TODAY.minusDays(15)));

        FineSummaryDto all = fineSummaryService.summarizeAll();

        assertThat(all.asOfDate()).isEqualTo(TODAY);
        assertThat(all.activeOverdueCount()).isEqualTo(2);
        assertThat(all.unpaidFineCount()).isEqualTo(1);
        assertThat(all.paidFineCount()).isEqualTo(1);
        assertThat(all.waivedFineCount()).isEqualTo(1);
        assertThat(all.allFineCount()).isEqualTo(3);
        assertThat(all.persistedUnpaidAmount()).isEqualByComparingTo("0.50");
        assertThat(all.pendingSyncDelta()).isEqualByComparingTo("3.00");
        assertThat(all.totalLiveUnpaidAmount()).isEqualByComparingTo("3.50");
        assertThat(all.pendingSyncCount()).isEqualTo(2);

        FineSummaryDto m1Summary = fineSummaryService.summarizeForMember("SYN-STU-2001");
        assertThat(m1Summary.activeOverdueCount()).isEqualTo(1);
        assertThat(m1Summary.unpaidFineCount()).isEqualTo(1);
        assertThat(m1Summary.persistedUnpaidAmount()).isEqualByComparingTo("0.50");
        assertThat(m1Summary.pendingSyncDelta()).isEqualByComparingTo("2.00");
        assertThat(m1Summary.totalLiveUnpaidAmount()).isEqualByComparingTo("2.50");
    }
}
