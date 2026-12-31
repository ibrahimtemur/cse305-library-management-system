/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for NotificationService creation, unread counts, and IDOR-safe read marking (LMS-017).
 */
package edu.adu.lms.unit;

import edu.adu.lms.circulation.NaturalIdGenerator;
import edu.adu.lms.circulation.NotificationService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Notification;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.domain.enums.NotificationType;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.NotificationRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private NaturalIdGenerator idGenerator;

    private NotificationService service;
    private Reservation reservation;
    private Member member;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new NotificationService(notificationRepository, idGenerator, clock);
        member = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        Book book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        reservation = new Reservation("RES-0001", member, book, null, 1, ReservationStatus.READY, TODAY.minusDays(2), TODAY, TODAY.plusDays(3));
    }

    @Test
    @DisplayName("createHoldReadyNotification persists HOLD_READY with barcode and holdUntil date")
    void createsHoldReadyNotification() {
        when(idGenerator.nextNotificationId()).thenReturn("NOTIF-0001");
        when(notificationRepository.saveAndFlush(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        Notification n = service.createHoldReadyNotification(reservation, "LMS-COPY-1001", TODAY.plusDays(3));

        assertThat(n.getNotificationId()).isEqualTo("NOTIF-0001");
        assertThat(n.getType()).isEqualTo(NotificationType.HOLD_READY);
        assertThat(n.getMessage()).contains("LMS-COPY-1001").contains("Clean Code").contains(TODAY.plusDays(3).toString());
        assertThat(n.isUnread()).isTrue();
    }

    @Test
    @DisplayName("createHoldExpiredNotification persists HOLD_EXPIRED")
    void createsHoldExpiredNotification() {
        when(idGenerator.nextNotificationId()).thenReturn("NOTIF-0002");
        when(notificationRepository.saveAndFlush(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        Notification n = service.createHoldExpiredNotification(reservation);
        assertThat(n.getType()).isEqualTo(NotificationType.HOLD_EXPIRED);
        assertThat(n.getMessage()).contains("expired");
    }

    @Test
    @DisplayName("createReservationCancelledNotification differentiates librarian vs member actor")
    void createsCancelledNotification() {
        when(idGenerator.nextNotificationId()).thenReturn("NOTIF-0003", "NOTIF-0004");
        when(notificationRepository.saveAndFlush(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        assertThat(service.createReservationCancelledNotification(reservation, true).getMessage())
                .contains("library staff");
        assertThat(service.createReservationCancelledNotification(reservation, false).getMessage())
                .contains("upon your request");
    }

    @Test
    @DisplayName("listForMember and countUnread return empty/zero on blank input")
    void blankInputsReturnDefaults() {
        assertThat(service.listForMember(" ")).isEmpty();
        assertThat(service.countUnread(null)).isZero();
        verify(notificationRepository, never()).findByMemberIdWithDetails(any());
    }

    @Test
    @DisplayName("markRead sets readOn for owner and returns false for blank/non-owner")
    void markReadIsIdorSafe() {
        Notification n = new Notification("NOTIF-0001", member, reservation, NotificationType.HOLD_READY, "Ready", TODAY, null);
        when(notificationRepository.findByNotificationIdAndMemberMemberId("NOTIF-0001", "SYN-STU-0001"))
                .thenReturn(Optional.of(n));
        when(notificationRepository.findByNotificationIdAndMemberMemberId("NOTIF-0001", "SYN-STU-0002"))
                .thenReturn(Optional.empty());

        assertThat(service.markRead("NOTIF-0001", "SYN-STU-0002")).isFalse();
        assertThat(service.markRead("", "SYN-STU-0001")).isFalse();
        assertThat(service.markRead("NOTIF-0001", "SYN-STU-0001")).isTrue();
        assertThat(n.getReadOn()).isEqualTo(TODAY);
        // Calling markRead again stays idempotent without extra flush
        assertThat(service.markRead("NOTIF-0001", "SYN-STU-0001")).isTrue();
        verify(notificationRepository).saveAndFlush(n);
    }
}
