/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: TDD regression tests reproducing Codex Sprint 3 review findings REV-S3-001..008 prior to production fixes.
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
import edu.adu.lms.domain.enums.NotificationType;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.NotificationRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "lms.seed.enabled=false",
        "lms.auth.demo.enabled=false",
        "lms.reservation.scheduling.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_rev_s3_regression;DB_CLOSE_DELAY=-1"
})
class Sprint3ReviewFindingsRegressionTest {

    @Autowired private BookRepository bookRepository;
    @Autowired private BookCopyRepository bookCopyRepository;
    @Autowired private MemberRepository memberRepository;
    @Autowired private LibrarianRepository librarianRepository;
    @Autowired private LoanRepository loanRepository;
    @Autowired private FineRepository fineRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private NotificationRepository notificationRepository;

    @Autowired private ReservationService reservationService;
    @Autowired private CheckoutService checkoutService;
    @Autowired private ReturnService returnService;
    @Autowired private LoanRenewalService loanRenewalService;
    @Autowired private FineSettlementService fineSettlementService;

    private String suffix;
    private Book book;
    private BookCopy copy1;
    private BookCopy copy2;
    private Member m1;
    private Member m2;
    private Member m3;
    private Member m4;
    private Librarian lib;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        today = LocalDate.now();
        suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String isbn = "978" + String.format("%010d", Math.abs(suffix.hashCode()) % 1_000_000_000);
        // Ensure unique valid ISBN-like key per test run (avoiding book table collision)
        while (bookRepository.existsByIsbn13(isbn)) {
            isbn = "978" + String.format("%010d", (int) (Math.random() * 1_000_000_000));
        }

        book = bookRepository.saveAndFlush(new Book(isbn, "Concurrency & Holds " + suffix, null,
                List.of("Goetz"), "Addison-Wesley", 2006, "CS", List.of("Concurrency"), 400, null, null, null, false));
        copy1 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-T-" + suffix + "-1", book, BookCopyStatus.AVAILABLE));
        copy2 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-T-" + suffix + "-2", book, BookCopyStatus.AVAILABLE));

        m1 = memberRepository.saveAndFlush(new Member("SYN-T-" + suffix + "-1", "One", "Test", "m1." + suffix.toLowerCase() + "@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", today));
        m2 = memberRepository.saveAndFlush(new Member("SYN-T-" + suffix + "-2", "Two", "Test", "m2." + suffix.toLowerCase() + "@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", today));
        m3 = memberRepository.saveAndFlush(new Member("SYN-T-" + suffix + "-3", "Three", "Test", "m3." + suffix.toLowerCase() + "@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", today));
        m4 = memberRepository.saveAndFlush(new Member("SYN-T-" + suffix + "-4", "Four", "Test", "m4." + suffix.toLowerCase() + "@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", today));
        lib = librarianRepository.findByUsernameIgnoreCase("syn-lib-rev-" + suffix)
                .orElseGet(() -> librarianRepository.saveAndFlush(new Librarian("syn-lib-rev-" + suffix, "Rev Lib", "rev." + suffix.toLowerCase() + "@synthetic.lms.local")));
    }

    @AfterEach
    void tearDown() {
        notificationRepository.deleteAll();
        reservationRepository.deleteAll();
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        bookCopyRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        librarianRepository.deleteAll();
    }

    @Test
    @DisplayName("REV-S3-001: Two consecutive copy returns promote only pos-1 to READY; 2nd copy becomes AVAILABLE")
    void revS3001OnlyOneReadyHoldPerTitleOnConsecutiveReturns() {
        checkoutService.checkout(m1.getMemberId(), copy1.getBarcode());
        checkoutService.checkout(m2.getMemberId(), copy2.getBarcode());

        Reservation r1 = reservationService.placeReservation(m3.getMemberId(), book.getIsbn13());
        Reservation r2 = reservationService.placeReservation(m4.getMemberId(), book.getIsbn13());
        assertThat(r1.getQueuePosition()).isEqualTo(1);
        assertThat(r2.getQueuePosition()).isEqualTo(2);

        ReturnResult ret1 = returnService.processReturn(copy1.getBarcode());
        assertThat(ret1.resultingCopyStatus()).isEqualTo(BookCopyStatus.RESERVED);
        assertThat(reservationRepository.findByReservationId(r1.getReservationId()).orElseThrow().getStatus())
                .isEqualTo(ReservationStatus.READY);

        ReturnResult ret2 = returnService.processReturn(copy2.getBarcode());
        assertThat(ret2.resultingCopyStatus()).isEqualTo(BookCopyStatus.AVAILABLE);
        assertThat(reservationRepository.findByReservationId(r2.getReservationId()).orElseThrow().getStatus())
                .isEqualTo(ReservationStatus.WAITING);
        long m4ReadyNotifs = notificationRepository.findByMemberIdWithDetails(m4.getMemberId()).stream()
                .filter(n -> n.getType() == NotificationType.HOLD_READY).count();
        assertThat(m4ReadyNotifs).isZero();
    }

    @Test
    @DisplayName("REV-S3-003: Concurrent desk renewals on the same loan allow strictly one success")
    void revS3003ConcurrentRenewalOnlyOneSucceeds() throws Exception {
        CheckoutResult co = checkoutService.checkout(m1.getMemberId(), copy1.getBarcode());
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        try {
            Runnable task = () -> {
                ready.countDown();
                try {
                    go.await(5, TimeUnit.SECONDS);
                    loanRenewalService.renewForDesk(co.loanId());
                    ok.incrementAndGet();
                } catch (LoanRenewalRejectedException ex) {
                    rejected.incrementAndGet();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            };
            Future<?> f1 = pool.submit(task);
            Future<?> f2 = pool.submit(task);
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            go.countDown();
            f1.get(10, TimeUnit.SECONDS);
            f2.get(10, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }
        assertThat(ok.get()).isEqualTo(1);
        assertThat(rejected.get()).isEqualTo(1);
        assertThat(loanRepository.findByLoanId(co.loanId()).orElseThrow().getRenewalCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("REV-S3-004: Concurrent payFine and waiveFine allow strictly one settlement")
    void revS3004ConcurrentFineSettlementOnlyOneSucceeds() throws Exception {
        Loan closed = loanRepository.saveAndFlush(new Loan("LOAN-FIN-" + suffix, m1, copy1,
                today.minusDays(40), today.minusDays(10), today.minusDays(5), LoanStatus.RETURNED, 0, null, null, null));
        Fine fine = fineRepository.saveAndFlush(new Fine("FINE-REV-" + suffix, closed, null, 5,
                new BigDecimal("1.25"), "TRY", FineStatus.UNPAID, today.minusDays(5), null));

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger already = new AtomicInteger();
        try {
            Future<?> f1 = pool.submit(() -> {
                ready.countDown();
                try {
                    go.await(5, TimeUnit.SECONDS);
                    fineSettlementService.payFine(fine.getFineId(), lib.getUsername());
                    ok.incrementAndGet();
                } catch (FineSettlementRejectedException ex) {
                    if ("ALREADY_SETTLED".equals(ex.getCode())) already.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            Future<?> f2 = pool.submit(() -> {
                ready.countDown();
                try {
                    go.await(5, TimeUnit.SECONDS);
                    fineSettlementService.waiveFine(fine.getFineId(), lib.getUsername());
                    ok.incrementAndGet();
                } catch (FineSettlementRejectedException ex) {
                    if ("ALREADY_SETTLED".equals(ex.getCode())) already.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            go.countDown();
            f1.get(10, TimeUnit.SECONDS);
            f2.get(10, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }
        assertThat(ok.get()).isEqualTo(1);
        assertThat(already.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("REV-S3-006: READY hold with null holdUntil is rejected at checkout")
    void revS3006NullHoldUntilRejectedAtCheckout() {
        copy1.setStatus(BookCopyStatus.RESERVED);
        bookCopyRepository.saveAndFlush(copy1);
        reservationRepository.saveAndFlush(new Reservation("RES-NULL-" + suffix, m1, book, copy1, 1,
                ReservationStatus.READY, today.minusDays(2), today.minusDays(1), null));

        EligibilityReport report = checkoutService.evaluate(m1.getMemberId(), copy1.getBarcode());
        assertThat(report.isEligible()).isFalse();
        assertThat(report.getViolations()).extracting(CheckoutViolation::code)
                .contains(CheckoutViolationCode.COPY_NOT_AVAILABLE);
    }

    @Test
    @DisplayName("REV-S3-007: Member holding ACTIVE loan on ISBN cannot borrow a 2nd copy of the same ISBN")
    void revS3007DuplicateActiveLoanSameIsbnRejected() {
        checkoutService.checkout(m1.getMemberId(), copy1.getBarcode());
        EligibilityReport report = checkoutService.evaluate(m1.getMemberId(), copy2.getBarcode());
        assertThat(report.isEligible()).isFalse();
        assertThat(report.getViolations()).extracting(CheckoutViolation::code)
                .contains(CheckoutViolationCode.ACTIVE_LOAN_EXISTS);
    }

    @Test
    @DisplayName("REV-S3-008: Member cancelling another member's closed reservation gets AccessDeniedException (403), not status leak")
    void revS3008CancelOtherMembersClosedReservationThrowsAccessDenied() {
        Reservation closed = new Reservation("RES-CLS-" + suffix, m1, book, null, null,
                ReservationStatus.CANCELLED, today.minusDays(5), null, null);
        closed.setClosedOn(today.minusDays(3));
        reservationRepository.saveAndFlush(closed);

        assertThatThrownBy(() -> reservationService.cancelReservation(closed.getReservationId(), m2.getMemberId(), null))
                .isInstanceOf(AccessDeniedException.class);
    }
}
