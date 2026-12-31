/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for Loan entities.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    Optional<Loan> findByLoanId(String loanId);

    Optional<Loan> findByBookCopyBarcodeAndStatus(String barcode, LoanStatus status);

    boolean existsByBookCopyBarcodeAndStatus(String barcode, LoanStatus status);

    List<Loan> findByMemberMemberIdAndStatus(String memberId, LoanStatus status);

    List<Loan> findByStatus(LoanStatus status);

    boolean existsByBookCopyBookIsbn13(String isbn13);

    boolean existsByBookCopyBookIsbn13AndStatus(String isbn13, LoanStatus status);

    long countByMemberMemberIdAndStatus(String memberId, LoanStatus status);

    boolean existsByMemberMemberIdAndStatusAndDueDateBefore(String memberId, LoanStatus status, LocalDate date);

    long countByMemberMemberIdAndStatusAndDueDateBefore(String memberId, LoanStatus status, LocalDate date);

    @Query("""
            SELECT MAX(l.returnDate)
            FROM Loan l
            WHERE l.member.memberId = :memberId
              AND l.bookCopy.book.isbn13 = :isbn13
              AND l.status = :status
              AND l.renewalCount >= 1
              AND l.returnDate IS NOT NULL
            """)
    Optional<LocalDate> findLatestRenewedReturnDate(
            @Param("memberId") String memberId,
            @Param("isbn13") String isbn13,
            @Param("status") LoanStatus status
    );

    @Query("""
            SELECT l
            FROM Loan l
            JOIN FETCH l.member
            JOIN FETCH l.bookCopy bc
            JOIN FETCH bc.book
            WHERE l.status = :status
              AND l.dueDate < :today
            ORDER BY l.dueDate ASC, l.loanId ASC
            """)
    List<Loan> findOverdueLoansWithDetails(
            @Param("status") LoanStatus status,
            @Param("today") LocalDate today
    );

    @Query("""
            SELECT l
            FROM Loan l
            JOIN FETCH l.bookCopy bc
            JOIN FETCH bc.book
            WHERE l.member.memberId = :memberId
            ORDER BY l.dueDate ASC, l.loanId ASC
            """)
    List<Loan> findByMemberIdWithDetails(@Param("memberId") String memberId);

    @Query("""
            SELECT l
            FROM Loan l
            JOIN FETCH l.member
            JOIN FETCH l.bookCopy bc
            JOIN FETCH bc.book
            WHERE l.loanId = :loanId
            """)
    Optional<Loan> findByLoanIdWithDetails(@Param("loanId") String loanId);

    @Query("SELECT l.loanId FROM Loan l")
    List<String> findAllLoanIds();

    @Query("SELECT l.bookCopy.book.isbn13 FROM Loan l WHERE l.loanId = :loanId")
    Optional<String> findBookIsbn13ByLoanId(@Param("loanId") String loanId);

    boolean existsByMemberMemberIdAndBookCopyBookIsbn13AndStatus(String memberId, String isbn13, LoanStatus status);
}
