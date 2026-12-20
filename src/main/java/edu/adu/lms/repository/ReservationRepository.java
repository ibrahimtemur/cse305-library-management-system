/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for Reservation entities.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByReservationId(String reservationId);

    List<Reservation> findByBookIsbn13OrderByQueuePositionAsc(String isbn13);

    List<Reservation> findByMemberMemberId(String memberId);

    List<Reservation> findByStatus(ReservationStatus status);

    Optional<Reservation> findByReadyCopyBarcode(String barcode);

    boolean existsByBookIsbn13(String isbn13);

    long countByBookIsbn13AndStatus(String isbn13, ReservationStatus status);
}
