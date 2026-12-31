/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Integration tests for FineSettlementService pay/waive rules, BR-010 active-loan guard, and BR-011 unblock reporting (LMS-011).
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "lms.seed.enabled=false",
        "lms.auth.demo.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_fine_settlement_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class FineSettlementServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedSettlementClock() {
            Instant instant = TODAY.atStartOfDay(ZoneOffset.UTC).toInstant();
            return Clock.fixed(instant, ZoneOffset.UTC);
        }
    }

    @Autowired
    private FineSettlementService fineSettlementService;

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

    private Librarian librarian;
    private Member member;
    private Book book;

    @BeforeEach
    void setup() {
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        bookCopyRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        librarianRepository.deleteAll();

        librarian = librarianRepository.saveAndFlush(new Librarian(
                "syn-lib-3001", "Desk Librarian", "syn-lib-3001@synthetic.lms.local"));
        member = memberRepository.saveAndFlush(new Member(
                "SYN-STU-3001", "Can", "Demir", "syn-stu-3001@synthetic.lms.local",
                MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY.minusDays(100)));
        book = bookRepository.saveAndFlush(new Book(
                "9780132350884", "Clean Code", null, List.of("Robert C. Martin"),
                "Prentice Hall", 2008, "Software", List.of("SE"), 464, null, null, null, false));
    }

    private Fine createFine(String fineId, String loanId, String barcode, LoanStatus loanStatus, FineStatus fineStatus) {
        BookCopy copy = bookCopyRepository.saveAndFlush(new BookCopy(
                barcode, book,
                loanStatus == LoanStatus.ACTIVE ? BookCopyStatus.LOANED
                        : (loanStatus == LoanStatus.LOST ? BookCopyStatus.LOST : BookCopyStatus.AVAILABLE)));
        LocalDate returnDate = loanStatus == LoanStatus.RETURNED ? TODAY.minusDays(5) : null;
        LocalDate lostDate = loanStatus == LoanStatus.LOST ? TODAY.minusDays(5) : null;
        Loan loan = loanRepository.saveAndFlush(new Loan(
                loanId, member, copy, TODAY.minusDays(45), TODAY.minusDays(15), returnDate,
                loanStatus, 0, null, lostDate, null));
        return fineRepository.saveAndFlush(new Fine(
                fineId, loan, fineStatus == FineStatus.UNPAID ? null : librarian,
                10, new BigDecimal("2.50"), "TRY", fineStatus,
                TODAY.minusDays(5), fineStatus == FineStatus.UNPAID ? null : TODAY.minusDays(1)));
    }

    @Test
    @DisplayName("payFine marks UNPAID fine on RETURNED loan as PAID and reports memberUnblocked=true")
    void payFineOnReturnedLoanUnblocksMember() {
        createFine("FINE-3001", "LOAN-3001", "LMS-COPY-3001", LoanStatus.RETURNED, FineStatus.UNPAID);

        FineSettlementResult result = fineSettlementService.payFine("FINE-3001", "syn-lib-3001");

        assertThat(result.fineId()).isEqualTo("FINE-3001");
        assertThat(result.newStatus()).isEqualTo(FineStatus.PAID);
        assertThat(result.settledOn()).isEqualTo(TODAY);
        assertThat(result.settledByUsername()).isEqualTo("syn-lib-3001");
        assertThat(result.remainingUnpaidFineCount()).isZero();
        assertThat(result.memberUnblocked()).isTrue();

        Fine persisted = fineRepository.findByFineIdWithDetails("FINE-3001").orElseThrow();
        assertThat(persisted.getStatus()).isEqualTo(FineStatus.PAID);
        assertThat(persisted.getSettledOn()).isEqualTo(TODAY);
        assertThat(persisted.getSettledBy().getUsername()).isEqualTo("syn-lib-3001");
    }

    @Test
    @DisplayName("waiveFine marks UNPAID fine on LOST loan as WAIVED and keeps member blocked when another UNPAID fine remains")
    void waiveFineOnLostLoanReportsRemainingUnpaid() {
        createFine("FINE-3002", "LOAN-3002", "LMS-COPY-3002", LoanStatus.LOST, FineStatus.UNPAID);
        createFine("FINE-3003", "LOAN-3003", "LMS-COPY-3003", LoanStatus.RETURNED, FineStatus.UNPAID);

        FineSettlementResult result = fineSettlementService.waiveFine("FINE-3002", "syn-lib-3001");

        assertThat(result.newStatus()).isEqualTo(FineStatus.WAIVED);
        assertThat(result.settledOn()).isEqualTo(TODAY);
        assertThat(result.remainingUnpaidFineCount()).isEqualTo(1);
        assertThat(result.memberUnblocked()).isFalse();
    }

    @Test
    @DisplayName("payFine keeps memberUnblocked=false when member is SUSPENDED")
    void suspendedMemberStaysBlockedAfterFineSettlement() {
        member.setStatus(MemberStatus.SUSPENDED);
        memberRepository.saveAndFlush(member);
        createFine("FINE-3004", "LOAN-3004", "LMS-COPY-3004", LoanStatus.RETURNED, FineStatus.UNPAID);

        FineSettlementResult result = fineSettlementService.payFine("FINE-3004", "syn-lib-3001");

        assertThat(result.remainingUnpaidFineCount()).isZero();
        assertThat(result.memberUnblocked()).isFalse();
    }

    @Test
    @DisplayName("payFine and waiveFine reject UNPAID fine on ACTIVE loan (BR-010)")
    void activeLoanFineRejected() {
        createFine("FINE-3005", "LOAN-3005", "LMS-COPY-3005", LoanStatus.ACTIVE, FineStatus.UNPAID);

        assertThatThrownBy(() -> fineSettlementService.payFine("FINE-3005", "syn-lib-3001"))
                .isInstanceOf(FineSettlementRejectedException.class)
                .extracting("code").isEqualTo("LOAN_STILL_ACTIVE");

        assertThatThrownBy(() -> fineSettlementService.waiveFine("FINE-3005", "syn-lib-3001"))
                .isInstanceOf(FineSettlementRejectedException.class)
                .extracting("code").isEqualTo("LOAN_STILL_ACTIVE");
    }

    @Test
    @DisplayName("payFine and waiveFine reject already PAID or WAIVED fines")
    void alreadySettledFinesRejected() {
        createFine("FINE-3006", "LOAN-3006", "LMS-COPY-3006", LoanStatus.RETURNED, FineStatus.PAID);
        createFine("FINE-3007", "LOAN-3007", "LMS-COPY-3007", LoanStatus.RETURNED, FineStatus.WAIVED);

        assertThatThrownBy(() -> fineSettlementService.payFine("FINE-3006", "syn-lib-3001"))
                .isInstanceOf(FineSettlementRejectedException.class)
                .extracting("code").isEqualTo("ALREADY_SETTLED");

        assertThatThrownBy(() -> fineSettlementService.waiveFine("FINE-3007", "syn-lib-3001"))
                .isInstanceOf(FineSettlementRejectedException.class)
                .extracting("code").isEqualTo("ALREADY_SETTLED");
    }

    @Test
    @DisplayName("payFine rejects missing fine or missing librarian")
    void missingFineOrLibrarianRejected() {
        createFine("FINE-3008", "LOAN-3008", "LMS-COPY-3008", LoanStatus.RETURNED, FineStatus.UNPAID);

        assertThatThrownBy(() -> fineSettlementService.payFine("FINE-9999", "syn-lib-3001"))
                .isInstanceOf(FineSettlementRejectedException.class)
                .extracting("code").isEqualTo("FINE_NOT_FOUND");

        assertThatThrownBy(() -> fineSettlementService.payFine("FINE-3008", "no-such-lib"))
                .isInstanceOf(FineSettlementRejectedException.class)
                .extracting("code").isEqualTo("LIBRARIAN_NOT_FOUND");
    }
}
