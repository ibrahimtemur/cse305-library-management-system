/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for ReservationExpiryService 3-day READY hold expiry and promotion (LMS-012, BR-013).
 */
package edu.adu.lms.unit;

import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.circulation.NotificationService;
import edu.adu.lms.circulation.ReservationExpiryService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationExpiryServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock private ReservationRepository reservationRepository;
    @Mock private BookRepository bookRepository;
    @Mock private CopyLifecycleService copyLifecycleService;
    @Mock private NotificationService notificationService;

    private ReservationExpiryService service;
    private Member m1;
    private Member m2;
    private Book book;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new ReservationExpiryService(reservationRepository, bookRepository, copyLifecycleService, notificationService, clock);
        m1 = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        m2 = new Member("SYN-STU-0002", "C", "D", "c@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
    }

    @Test
    @DisplayName("expireOverdueHolds returns 0 when no READY hold is past holdUntil")
    void noExpiredHolds() {
        when(reservationRepository.findDistinctIsbn13sByStatusAndHoldUntilBefore(ReservationStatus.READY, TODAY)).thenReturn(List.of());
        assertThat(service.expireOverdueHolds()).isZero();
    }

    @Test
    @DisplayName("expireOverdueHolds releases copy to AVAILABLE when no WAITING member exists")
    void expiresAndReleasesCopy() {
        BookCopy held = new BookCopy("LMS-COPY-1001", book, BookCopyStatus.RESERVED);
        Reservation exp = new Reservation("RES-1", m1, book, held, 1, ReservationStatus.READY, TODAY.minusDays(6), TODAY.minusDays(4), TODAY.minusDays(1));
        when(reservationRepository.findDistinctIsbn13sByStatusAndHoldUntilBefore(ReservationStatus.READY, TODAY)).thenReturn(List.of(book.getIsbn13()));
        when(reservationRepository.findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(book.getIsbn13(), ReservationStatus.READY))
                .thenReturn(List.of(exp));
        when(reservationRepository.findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(book.getIsbn13(), ReservationStatus.WAITING))
                .thenReturn(List.of());
        when(reservationRepository.findByBookIsbn13AndStatusInOrderByQueuePositionAscCreatedOnAscIdAsc(book.getIsbn13(), List.of(ReservationStatus.READY, ReservationStatus.WAITING)))
                .thenReturn(List.of());

        assertThat(service.expireOverdueHolds()).isEqualTo(1);
        assertThat(exp.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
        assertThat(exp.getReadyCopy()).isNull();
        verify(notificationService).createHoldExpiredNotification(exp);
        verify(copyLifecycleService).changeStatus("LMS-COPY-1001", BookCopyStatus.AVAILABLE);
    }

    @Test
    @DisplayName("expireOverdueHolds promotes next WAITING member with 3-day holdUntil and HOLD_READY notification")
    void expiresAndPromotesNext() {
        BookCopy held = new BookCopy("LMS-COPY-1001", book, BookCopyStatus.RESERVED);
        Reservation exp = new Reservation("RES-1", m1, book, held, 1, ReservationStatus.READY, TODAY.minusDays(6), TODAY.minusDays(4), TODAY.minusDays(1));
        Reservation next = new Reservation("RES-2", m2, book, null, 2, ReservationStatus.WAITING, TODAY.minusDays(5), null, null);
        when(reservationRepository.findDistinctIsbn13sByStatusAndHoldUntilBefore(ReservationStatus.READY, TODAY)).thenReturn(List.of(book.getIsbn13()));
        when(reservationRepository.findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(book.getIsbn13(), ReservationStatus.READY))
                .thenReturn(List.of(exp));
        when(reservationRepository.findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(book.getIsbn13(), ReservationStatus.WAITING))
                .thenReturn(List.of(next));
        when(reservationRepository.existsByBookIsbn13AndStatus(book.getIsbn13(), ReservationStatus.READY)).thenReturn(false);
        when(reservationRepository.findByBookIsbn13AndStatusInOrderByQueuePositionAscCreatedOnAscIdAsc(book.getIsbn13(), List.of(ReservationStatus.READY, ReservationStatus.WAITING)))
                .thenReturn(List.of(next));

        assertThat(service.expireOverdueHolds()).isEqualTo(1);
        assertThat(next.getStatus()).isEqualTo(ReservationStatus.READY);
        assertThat(next.getQueuePosition()).isEqualTo(1);
        assertThat(next.getHoldUntil()).isEqualTo(TODAY.plusDays(3));
        verify(notificationService).createHoldExpiredNotification(exp);
        verify(notificationService).createHoldReadyNotification(next, "LMS-COPY-1001", TODAY.plusDays(3));
    }
}
