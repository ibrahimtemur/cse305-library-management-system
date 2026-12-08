/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for Loan entities.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
