/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: In-app hold notification JPA entity (DEC-31 / CON-004 / LMS-017 / LMS-012).
 */
package edu.adu.lms.domain;

import edu.adu.lms.domain.enums.NotificationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_id", nullable = false, unique = true, length = 32)
    private String notificationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 32)
    private NotificationType type;

    @Column(name = "message", nullable = false, length = 500)
    private String message;

    @Column(name = "created_on", nullable = false)
    private LocalDate createdOn;

    @Column(name = "read_on")
    private LocalDate readOn;

    protected Notification() {
    }

    public Notification(
            String notificationId,
            Member member,
            Reservation reservation,
            NotificationType type,
            String message,
            LocalDate createdOn,
            LocalDate readOn
    ) {
        this.notificationId = notificationId;
        this.member = member;
        this.reservation = reservation;
        this.type = type;
        this.message = message;
        this.createdOn = createdOn;
        this.readOn = readOn;
    }

    public Long getId() {
        return id;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public Member getMember() {
        return member;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public NotificationType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public LocalDate getReadOn() {
        return readOn;
    }

    public void setReadOn(LocalDate readOn) {
        this.readOn = readOn;
    }

    public boolean isUnread() {
        return readOn == null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Notification other)) {
            return false;
        }
        return notificationId != null && Objects.equals(notificationId, other.notificationId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
