/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Service managing in-app hold notifications with IDOR-safe read marking (DEC-31 / CON-004 / LMS-017).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Notification;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.NotificationType;
import edu.adu.lms.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NaturalIdGenerator idGenerator;
    private final Clock clock;

    public NotificationService(
            NotificationRepository notificationRepository,
            NaturalIdGenerator idGenerator,
            Clock clock
    ) {
        this.notificationRepository = notificationRepository;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    @Transactional
    public Notification createHoldReadyNotification(Reservation reservation, String copyBarcode, LocalDate holdUntil) {
        String message = "Your reserved copy " + copyBarcode + " of '" + reservation.getBook().getTitle()
                + "' is READY for pickup until " + holdUntil + " (3-day hold window, BR-013).";
        return saveNotification(reservation.getMember(), reservation, NotificationType.HOLD_READY, message);
    }

    @Transactional
    public Notification createHoldExpiredNotification(Reservation reservation) {
        String message = "Your pickup hold for '" + reservation.getBook().getTitle()
                + "' expired after the 3-day pickup window (BR-013).";
        return saveNotification(reservation.getMember(), reservation, NotificationType.HOLD_EXPIRED, message);
    }

    @Transactional
    public Notification createReservationCancelledNotification(Reservation reservation, boolean byLibrarian) {
        String actor = byLibrarian ? "by library staff" : "upon your request";
        String message = "Your reservation " + reservation.getReservationId() + " for '"
                + reservation.getBook().getTitle() + "' was cancelled " + actor + ".";
        return saveNotification(reservation.getMember(), reservation, NotificationType.RESERVATION_CANCELLED, message);
    }

    @Transactional(readOnly = true)
    public List<Notification> listForMember(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return List.of();
        }
        return notificationRepository.findByMemberIdWithDetails(memberId.trim());
    }

    @Transactional(readOnly = true)
    public long countUnread(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return 0;
        }
        return notificationRepository.countByMemberMemberIdAndReadOnIsNull(memberId.trim());
    }

    @Transactional
    public boolean markRead(String notificationId, String ownerMemberId) {
        if (notificationId == null || notificationId.isBlank() || ownerMemberId == null || ownerMemberId.isBlank()) {
            return false;
        }
        return notificationRepository.findByNotificationIdAndMemberMemberId(notificationId.trim(), ownerMemberId.trim())
                .map(notification -> {
                    if (notification.getReadOn() == null) {
                        notification.setReadOn(LocalDate.now(clock));
                        notificationRepository.saveAndFlush(notification);
                    }
                    return true;
                })
                .orElse(false);
    }

    private Notification saveNotification(Member member, Reservation reservation, NotificationType type, String message) {
        Notification notification = new Notification(
                idGenerator.nextNotificationId(),
                member,
                reservation,
                type,
                message,
                LocalDate.now(clock),
                null
        );
        return notificationRepository.saveAndFlush(notification);
    }
}
