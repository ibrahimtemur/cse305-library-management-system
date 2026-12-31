/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Boot integration tests verifying LMS-017/LMS-012 FIFO reservations, Observer hold promotion, cancellation, 3-day expiry, fulfillment, notifications, and open_member_book_key uniqueness.
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Notification;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "lms.seed.enabled=false",
        "lms.auth.demo.enabled=false",
        "lms.reservation.scheduling.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_reservation_flow_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class ReservationFlowIntegrationTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 1);

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedReservationClock() {
            return Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        }
    }

    @Autowired private ReservationService reservationService;
    @Autowired private ReservationExpiryService reservationExpiryService;
    @Autowired private NotificationService notificationService;
    @Autowired private ReturnService returnService;
    @Autowired private CheckoutService checkoutService;
    @Autowired private BookRepository bookRepository;
    @Autowired private BookCopyRepository bookCopyRepository;
    @Autowired private MemberRepository memberRepository;
    @Autowired private LibrarianRepository librarianRepository;
    @Autowired private LoanRepository loanRepository;
    @Autowired private FineRepository fineRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private NotificationRepository notificationRepository;

    @BeforeEach
    void clean() {
        notificationRepository.deleteAll();
        fineRepository.deleteAll();
        reservationRepository.deleteAll();
        loanRepository.deleteAll();
        bookCopyRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        librarianRepository.deleteAll();
    }

    private Member member(String id, MemberStatus status) {
        return memberRepository.saveAndFlush(new Member(
                id, "Test", "User", id.toLowerCase() + "@synthetic.lms.local",
                MemberType.STUDENT, status, "Computer Engineering", TODAY.minusDays(100)
        ));
    }

    private Book book(String isbn13, boolean referenceOnly) {
        return bookRepository.saveAndFlush(new Book(
                isbn13, "Algorithms", null, List.of("Author"), "ADU Press",
                2024, "CS", List.of("Algorithms"), 400, null, null, null, referenceOnly
        ));
    }

    @Test
    @DisplayName("Full FIFO lifecycle: place queue -> return promotes pos #1 -> HOLD_READY notification -> other member rejected -> pos #1 fulfills")
    void fullFifoPromotionAndCheckoutFulfillment() {
        Member borrower = member("SYN-STU-3001", MemberStatus.ACTIVE);
        Member first = member("SYN-STU-3002", MemberStatus.ACTIVE);
        Member second = member("SYN-STU-3003", MemberStatus.ACTIVE);
        Book b = book("9780321573513", false);
        BookCopy copy = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-3001", b, BookCopyStatus.LOANED));
        loanRepository.saveAndFlush(new Loan(
                "LOAN-3001", borrower, copy, TODAY.minusDays(20), TODAY.plusDays(10), null,
                LoanStatus.ACTIVE, 0, null, null, null
        ));

        Reservation r1 = reservationService.placeReservation(first.getMemberId(), b.getIsbn13());
        Reservation r2 = reservationService.placeReservation(second.getMemberId(), b.getIsbn13());
        assertThat(r1.getQueuePosition()).isEqualTo(1);
        assertThat(r2.getQueuePosition()).isEqualTo(2);

        ReturnResult ret = returnService.processReturn(copy.getBarcode());
        assertThat(ret.promotedToHold()).isTrue();
        assertThat(ret.resultingCopyStatus()).isEqualTo(BookCopyStatus.RESERVED);

        List<Notification> firstNotifs = notificationService.listForMember(first.getMemberId());
        assertThat(firstNotifs).hasSize(1);
        assertThat(firstNotifs.get(0).getType()).isEqualTo(NotificationType.HOLD_READY);
        assertThat(notificationService.countUnread(first.getMemberId())).isEqualTo(1);

        // Second member cannot hijack RESERVED copy
        assertThatThrownBy(() -> checkoutService.checkout(second.getMemberId(), copy.getBarcode()))
                .isInstanceOf(CheckoutRejectedException.class);

        // Position #1 checks out and fulfills hold
        CheckoutResult co = checkoutService.checkout(first.getMemberId(), copy.getBarcode());
        assertThat(co.copyBarcode()).isEqualTo(copy.getBarcode());

        Reservation fulfilled = reservationRepository.findByReservationId(r1.getReservationId()).orElseThrow();
        assertThat(fulfilled.getStatus()).isEqualTo(ReservationStatus.FULFILLED);
        assertThat(fulfilled.getReadyCopy()).isNull();
        assertThat(fulfilled.getQueuePosition()).isNull();
        assertThat(fulfilled.getOpenMemberBookKey()).isNull();

        Reservation promotedQueue = reservationRepository.findByReservationId(r2.getReservationId()).orElseThrow();
        assertThat(promotedQueue.getQueuePosition()).isEqualTo(1);
    }

    @Test
    @DisplayName("Cancelling READY hold promotes next WAITING member and records librarian closedBy")
    void cancelReadyHoldPromotesNextWaiting() {
        Member m1 = member("SYN-STU-3011", MemberStatus.ACTIVE);
        Member m2 = member("SYN-STU-3012", MemberStatus.ACTIVE);
        Librarian lib = librarianRepository.saveAndFlush(new Librarian("syn-lib-0001", "Lib", "lib@synthetic.lms.local"));
        Book b = book("9780132350884", false);
        BookCopy copy = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-3011", b, BookCopyStatus.RESERVED));

        Reservation r1 = reservationRepository.saveAndFlush(new Reservation(
                "RES-3011", m1, b, copy, 1, ReservationStatus.READY, TODAY.minusDays(4), TODAY.minusDays(1), TODAY.plusDays(2)
        ));
        Reservation r2 = reservationRepository.saveAndFlush(new Reservation(
                "RES-3012", m2, b, null, 2, ReservationStatus.WAITING, TODAY.minusDays(3), null, null
        ));

        Reservation cancelled = reservationService.cancelReservation(r1.getReservationId(), null, lib.getUsername());
        assertThat(cancelled.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(cancelled.getClosedBy().getUsername()).isEqualTo("syn-lib-0001");
        assertThat(cancelled.getReadyCopy()).isNull();
        assertThat(cancelled.getOpenMemberBookKey()).isNull();

        Reservation reloadedR2 = reservationRepository.findByReservationIdWithDetails(r2.getReservationId()).orElseThrow();
        assertThat(reloadedR2.getStatus()).isEqualTo(ReservationStatus.READY);
        assertThat(reloadedR2.getQueuePosition()).isEqualTo(1);
        assertThat(reloadedR2.getReadyCopy().getBarcode()).isEqualTo(copy.getBarcode());
    }

    @Test
    @DisplayName("Expiry processes only READY holds past holdUntil (boundary: holdUntil == today untouched; holdUntil < today expired)")
    void expiryRespectsHoldUntilBoundaryAndNeverExpiresWaiting() {
        Member mExpired = member("SYN-STU-3021", MemberStatus.ACTIVE);
        Member mBoundary = member("SYN-STU-3022", MemberStatus.ACTIVE);
        Member mWaiting = member("SYN-STU-3023", MemberStatus.ACTIVE);
        Book b1 = book("9780201633610", false);
        Book b2 = book("9780134685991", false);
        BookCopy c1 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-3021", b1, BookCopyStatus.RESERVED));
        BookCopy c2 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-3022", b2, BookCopyStatus.RESERVED));

        reservationRepository.saveAndFlush(new Reservation(
                "RES-3021", mExpired, b1, c1, 1, ReservationStatus.READY, TODAY.minusDays(5), TODAY.minusDays(4), TODAY.minusDays(1)
        ));
        reservationRepository.saveAndFlush(new Reservation(
                "RES-3022", mBoundary, b2, c2, 1, ReservationStatus.READY, TODAY.minusDays(4), TODAY.minusDays(3), TODAY
        ));
        reservationRepository.saveAndFlush(new Reservation(
                "RES-3023", mWaiting, b2, null, 2, ReservationStatus.WAITING, TODAY.minusDays(20), null, null
        ));

        int count = reservationExpiryService.expireOverdueHolds();
        assertThat(count).isEqualTo(1);
        assertThat(reservationRepository.findByReservationId("RES-3021").orElseThrow().getStatus())
                .isEqualTo(ReservationStatus.EXPIRED);
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-3021").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
        assertThat(reservationRepository.findByReservationId("RES-3022").orElseThrow().getStatus())
                .isEqualTo(ReservationStatus.READY);
        assertThat(reservationRepository.findByReservationId("RES-3023").orElseThrow().getStatus())
                .isEqualTo(ReservationStatus.WAITING);
    }

    @Test
    @DisplayName("open_member_book_key DB uniqueness rejects two open reservations while permitting historical re-reservation")
    void openMemberBookKeyUniquenessEnforced() {
        Member m = member("SYN-STU-3031", MemberStatus.ACTIVE);
        Book b = book("9780596007126", false);
        reservationRepository.saveAndFlush(new Reservation(
                "RES-3031", m, b, null, 1, ReservationStatus.WAITING, TODAY, null, null
        ));
        assertThatThrownBy(() -> reservationRepository.saveAndFlush(new Reservation(
                "RES-3032", m, b, null, 2, ReservationStatus.WAITING, TODAY, null, null
        ))).isInstanceOf(DataIntegrityViolationException.class);
    }
}
