/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Integration tests for LoanRenewalService covering BR-004, BR-005, BR-006 cooldown, BR-011 blocks, hold expiry, and IDOR checks (LMS-014).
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.access.AccessDeniedException;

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
        "lms.reservation.scheduling.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_loan_renewal_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class LoanRenewalServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedRenewalClock() {
            Instant instant = TODAY.atStartOfDay(ZoneOffset.UTC).toInstant();
            return Clock.fixed(instant, ZoneOffset.UTC);
        }
    }

    @Autowired
    private LoanRenewalService loanRenewalService;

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

    @Autowired
    private ReturnService returnService;

    @Autowired
    private CheckoutService checkoutService;

    private Member memberA;
    private Member memberB;
    private Book book;

    @BeforeEach
    void setup() {
        notificationRepository.deleteAll();
        reservationRepository.deleteAll();
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        bookCopyRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        librarianRepository.deleteAll();

        memberA = memberRepository.saveAndFlush(new Member(
                "SYN-STU-4001", "Ali", "Yilmaz", "syn-stu-4001@synthetic.lms.local",
                MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY.minusDays(120)));
        memberB = memberRepository.saveAndFlush(new Member(
                "SYN-STU-4002", "Veli", "Kaya", "syn-stu-4002@synthetic.lms.local",
                MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY.minusDays(120)));
        book = bookRepository.saveAndFlush(new Book(
                "9780134685991", "Effective Java", null, List.of("Joshua Bloch"),
                "Addison-Wesley", 2018, "Software", List.of("Java"), 412, null, null, null, false));
    }

    private Loan createActiveLoan(String loanId, Member m, String barcode, LocalDate checkoutDate, int renewalCount) {
        BookCopy copy = bookCopyRepository.saveAndFlush(new BookCopy(barcode, book, BookCopyStatus.LOANED));
        return loanRepository.saveAndFlush(new Loan(
                loanId, m, copy, checkoutDate, checkoutDate.plusDays(30), null,
                LoanStatus.ACTIVE, renewalCount, renewalCount > 0 ? TODAY.minusDays(5) : null, null, null));
    }

    @Test
    @DisplayName("Eligible loan renews once to checkoutDate + 60 and sets renewedOn=today (BR-005)")
    void renewEligibleLoanSetsDueDateToCheckoutPlus60() {
        LocalDate checkoutDate = TODAY.minusDays(20);
        createActiveLoan("LOAN-4001", memberA, "LMS-COPY-4001", checkoutDate, 0);

        LoanRenewalResult result = loanRenewalService.renewForMember("LOAN-4001", "SYN-STU-4001");

        assertThat(result.loanId()).isEqualTo("LOAN-4001");
        assertThat(result.previousDueDate()).isEqualTo(checkoutDate.plusDays(30));
        assertThat(result.newDueDate()).isEqualTo(checkoutDate.plusDays(60));
        assertThat(result.renewedOn()).isEqualTo(TODAY);
        assertThat(result.renewalCount()).isEqualTo(1);

        Loan saved = loanRepository.findByLoanId("LOAN-4001").orElseThrow();
        assertThat(saved.getRenewalCount()).isEqualTo(1);
        assertThat(saved.getRenewedOn()).isEqualTo(TODAY);
        assertThat(saved.getDueDate()).isEqualTo(checkoutDate.plusDays(60));
    }

    @Test
    @DisplayName("Second renewal is rejected (BR-005)")
    void secondRenewalRejected() {
        createActiveLoan("LOAN-4002", memberA, "LMS-COPY-4002", TODAY.minusDays(15), 1);

        assertThatThrownBy(() -> loanRenewalService.renewForMember("LOAN-4002", "SYN-STU-4001"))
                .isInstanceOf(LoanRenewalRejectedException.class)
                .extracting("code").isEqualTo("MAX_RENEWALS_REACHED");
    }

    @Test
    @DisplayName("Overdue loan cannot be renewed (BR-004)")
    void overdueLoanRejected() {
        createActiveLoan("LOAN-4003", memberA, "LMS-COPY-4003", TODAY.minusDays(31), 0);

        assertThatThrownBy(() -> loanRenewalService.renewForMember("LOAN-4003", "SYN-STU-4001"))
                .isInstanceOf(LoanRenewalRejectedException.class)
                .extracting("code").isEqualTo("LOAN_OVERDUE");
    }

    @Test
    @DisplayName("SUSPENDED member, other overdue loan, or UNPAID fine blocks renewal (BR-011)")
    void blockedMemberCannotRenew() {
        createActiveLoan("LOAN-4004", memberA, "LMS-COPY-4004", TODAY.minusDays(10), 0);

        // Suspended
        memberA.setStatus(MemberStatus.SUSPENDED);
        memberRepository.saveAndFlush(memberA);
        assertThatThrownBy(() -> loanRenewalService.renewForMember("LOAN-4004", "SYN-STU-4001"))
                .isInstanceOf(LoanRenewalRejectedException.class)
                .extracting("code").isEqualTo("MEMBER_SUSPENDED");

        // Active with another overdue loan
        memberA.setStatus(MemberStatus.ACTIVE);
        memberRepository.saveAndFlush(memberA);
        Loan otherOverdue = createActiveLoan("LOAN-4005", memberA, "LMS-COPY-4005", TODAY.minusDays(35), 0);
        assertThatThrownBy(() -> loanRenewalService.renewForMember("LOAN-4004", "SYN-STU-4001"))
                .isInstanceOf(LoanRenewalRejectedException.class)
                .extracting("code").isEqualTo("OTHER_OVERDUE_LOAN");

        // Return overdue loan and attach UNPAID fine
        otherOverdue.setStatus(LoanStatus.RETURNED);
        otherOverdue.setReturnDate(TODAY.minusDays(1));
        loanRepository.saveAndFlush(otherOverdue);
        fineRepository.saveAndFlush(new Fine(
                "FINE-4001", otherOverdue, null, 4, new BigDecimal("1.00"), "TRY",
                FineStatus.UNPAID, TODAY.minusDays(1), null));
        assertThatThrownBy(() -> loanRenewalService.renewForMember("LOAN-4004", "SYN-STU-4001"))
                .isInstanceOf(LoanRenewalRejectedException.class)
                .extracting("code").isEqualTo("UNPAID_FINE");
    }

    @Test
    @DisplayName("WAITING or active READY reservation blocks renewal; terminal reservations allow renewal; expired READY expires first (BR-004)")
    void reservedGuardAndExpiryOrdering() {
        createActiveLoan("LOAN-4006", memberA, "LMS-COPY-4006", TODAY.minusDays(10), 0);

        // Terminal reservations do not block
        reservationRepository.saveAndFlush(new Reservation(
                "RES-4001", memberB, book, TODAY.minusDays(20), null, null, null, ReservationStatus.CANCELLED));
        reservationRepository.saveAndFlush(new Reservation(
                "RES-4002", memberB, book, TODAY.minusDays(19), null, null, null, ReservationStatus.EXPIRED));
        reservationRepository.saveAndFlush(new Reservation(
                "RES-4003", memberB, book, TODAY.minusDays(18), null, null, null, ReservationStatus.FULFILLED));

        // Expired READY hold should be expired first and then allow renewal
        BookCopy heldCopy = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-4007", book, BookCopyStatus.RESERVED));
        Reservation expiredReady = new Reservation(
                "RES-4004", memberB, book, TODAY.minusDays(6), 1, TODAY.minusDays(5), TODAY.minusDays(2), ReservationStatus.READY);
        expiredReady.setReadyCopy(heldCopy);
        reservationRepository.saveAndFlush(expiredReady);

        LoanRenewalResult ok = loanRenewalService.renewForMember("LOAN-4006", "SYN-STU-4001");
        assertThat(ok.renewalCount()).isEqualTo(1);
        assertThat(reservationRepository.findByReservationId("RES-4004").orElseThrow().getStatus())
                .isEqualTo(ReservationStatus.EXPIRED);

        // Now test WAITING reservation blocks renewal on another loan
        createActiveLoan("LOAN-4007", memberA, "LMS-COPY-4008", TODAY.minusDays(10), 0);
        reservationRepository.saveAndFlush(new Reservation(
                "RES-4005", memberB, book, TODAY.minusDays(1), 1, null, null, ReservationStatus.WAITING));

        assertThatThrownBy(() -> loanRenewalService.renewForDesk("LOAN-4007"))
                .isInstanceOf(LoanRenewalRejectedException.class)
                .extracting("code").isEqualTo("BOOK_RESERVED");
    }

    @Test
    @DisplayName("Member cannot renew another member's loan (IDOR throws AccessDeniedException)")
    void idorBlocked() {
        createActiveLoan("LOAN-4008", memberA, "LMS-COPY-4009", TODAY.minusDays(10), 0);

        assertThatThrownBy(() -> loanRenewalService.renewForMember("LOAN-4008", "SYN-STU-4002"))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(loanRepository.findByLoanId("LOAN-4008").orElseThrow().getRenewalCount()).isZero();
    }

    @Test
    @DisplayName("Returning a renewed loan triggers the 30-day post-renewal cooldown (BR-006)")
    void returningRenewedLoanTriggersCooldown() {
        createActiveLoan("LOAN-4009", memberA, "LMS-COPY-4010", TODAY.minusDays(10), 0);
        loanRenewalService.renewForMember("LOAN-4009", "SYN-STU-4001");

        returnService.processReturn(new ReturnRequest("LMS-COPY-4010"));

        EligibilityReport report = checkoutService.evaluate("SYN-STU-4001", "LMS-COPY-4010");
        assertThat(report.eligible()).isFalse();
        assertThat(report.violations())
                .extracting(CheckoutViolation::code)
                .contains(CheckoutViolationCode.COOLDOWN_ACTIVE);
    }
}
