/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for Reservation entities with FIFO, expiry, and open-state queries (LMS-017 / LMS-012).
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByReservationId(String reservationId);

    List<Reservation> findByBookIsbn13OrderByQueuePositionAsc(String isbn13);

    List<Reservation> findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(
            String isbn13,
            ReservationStatus status
    );

    List<Reservation> findByBookIsbn13AndStatusInOrderByQueuePositionAscCreatedOnAscIdAsc(
            String isbn13,
            Collection<ReservationStatus> statuses
    );

    List<Reservation> findByMemberMemberId(String memberId);

    List<Reservation> findByStatus(ReservationStatus status);

    List<Reservation> findByStatusAndHoldUntilBefore(ReservationStatus status, LocalDate date);

    Optional<Reservation> findByReadyCopyBarcode(String barcode);

    boolean existsByBookIsbn13(String isbn13);

    boolean existsByBookIsbn13AndStatusIn(String isbn13, Collection<ReservationStatus> statuses);

    boolean existsByMemberMemberIdAndBookIsbn13AndStatusIn(
            String memberId,
            String isbn13,
            Collection<ReservationStatus> statuses
    );

    long countByBookIsbn13AndStatus(String isbn13, ReservationStatus status);

    long countByBookIsbn13AndStatusIn(String isbn13, Collection<ReservationStatus> statuses);

    long countByStatus(ReservationStatus status);

    @Query("""
            SELECT r
            FROM Reservation r
            JOIN FETCH r.book
            LEFT JOIN FETCH r.readyCopy
            WHERE r.member.memberId = :memberId
            ORDER BY r.queuePosition ASC, r.createdOn ASC, r.reservationId ASC
            """)
    List<Reservation> findByMemberIdWithDetails(@Param("memberId") String memberId);

    @Query("""
            SELECT r
            FROM Reservation r
            JOIN FETCH r.member
            JOIN FETCH r.book
            LEFT JOIN FETCH r.readyCopy
            LEFT JOIN FETCH r.closedBy
            ORDER BY r.book.isbn13 ASC, r.queuePosition ASC, r.createdOn ASC, r.id ASC
            """)
    List<Reservation> findAllWithDetails();

    @Query("""
            SELECT r
            FROM Reservation r
            JOIN FETCH r.member
            JOIN FETCH r.book
            LEFT JOIN FETCH r.readyCopy
            WHERE r.reservationId = :reservationId
            """)
    Optional<Reservation> findByReservationIdWithDetails(@Param("reservationId") String reservationId);

    @Query("SELECT r.reservationId FROM Reservation r")
    List<String> findAllReservationIds();
}
