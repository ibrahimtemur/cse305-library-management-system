/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Title-level FIFO reservation JPA entity with optional READY hold copy binding.
 */
package edu.adu.lms.domain;

import edu.adu.lms.domain.enums.ReservationStatus;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reservation_id", nullable = false, unique = true, length = 32)
    private String reservationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ready_copy_id", unique = true)
    private BookCopy readyCopy;

    @Column(name = "queue_position", nullable = false)
    private Integer queuePosition;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "created_on", nullable = false)
    private LocalDate createdOn;

    @Column(name = "ready_on")
    private LocalDate readyOn;

    @Column(name = "hold_until")
    private LocalDate holdUntil;

    protected Reservation() {
    }

    public Reservation(
            String reservationId,
            Member member,
            Book book,
            BookCopy readyCopy,
            Integer queuePosition,
            ReservationStatus status,
            LocalDate createdOn,
            LocalDate readyOn,
            LocalDate holdUntil
    ) {
        this.reservationId = reservationId;
        this.member = member;
        this.book = book;
        this.readyCopy = readyCopy;
        this.queuePosition = queuePosition;
        this.status = status;
        this.createdOn = createdOn;
        this.readyOn = readyOn;
        this.holdUntil = holdUntil;
    }

    public Long getId() {
        return id;
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public BookCopy getReadyCopy() {
        return readyCopy;
    }

    public void setReadyCopy(BookCopy readyCopy) {
        this.readyCopy = readyCopy;
    }

    public Integer getQueuePosition() {
        return queuePosition;
    }

    public void setQueuePosition(Integer queuePosition) {
        this.queuePosition = queuePosition;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(LocalDate createdOn) {
        this.createdOn = createdOn;
    }

    public LocalDate getReadyOn() {
        return readyOn;
    }

    public void setReadyOn(LocalDate readyOn) {
        this.readyOn = readyOn;
    }

    public LocalDate getHoldUntil() {
        return holdUntil;
    }

    public void setHoldUntil(LocalDate holdUntil) {
        this.holdUntil = holdUntil;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reservation other)) {
            return false;
        }
        return reservationId != null && Objects.equals(reservationId, other.reservationId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
