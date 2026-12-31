/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for Fine entities.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.enums.FineStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FineRepository extends JpaRepository<Fine, Long> {

    Optional<Fine> findByFineId(String fineId);

    Optional<Fine> findByLoanLoanId(String loanId);

    List<Fine> findByLoanMemberMemberIdAndStatus(String memberId, FineStatus status);

    List<Fine> findByStatus(FineStatus status);

    @Query("""
            SELECT f
            FROM Fine f
            JOIN FETCH f.loan l
            JOIN FETCH l.member
            JOIN FETCH l.bookCopy bc
            JOIN FETCH bc.book
            LEFT JOIN FETCH f.settledBy
            ORDER BY f.assessedOn DESC, f.fineId DESC
            """)
    List<Fine> findAllWithDetails();

    @Query("""
            SELECT f
            FROM Fine f
            JOIN FETCH f.loan l
            JOIN FETCH l.bookCopy bc
            JOIN FETCH bc.book
            LEFT JOIN FETCH f.settledBy
            WHERE l.member.memberId = :memberId
            ORDER BY f.assessedOn DESC, f.fineId DESC
            """)
    List<Fine> findByMemberIdWithDetails(@Param("memberId") String memberId);

    @Query("""
            SELECT f
            FROM Fine f
            JOIN FETCH f.loan l
            JOIN FETCH l.member
            JOIN FETCH l.bookCopy bc
            JOIN FETCH bc.book
            LEFT JOIN FETCH f.settledBy
            WHERE f.fineId = :fineId
            """)
    Optional<Fine> findByFineIdWithDetails(@Param("fineId") String fineId);

    @Query("SELECT f.fineId FROM Fine f")
    List<String> findAllFineIds();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Fine f WHERE f.fineId = :fineId")
    Optional<Fine> findByFineIdForUpdate(@Param("fineId") String fineId);
}
