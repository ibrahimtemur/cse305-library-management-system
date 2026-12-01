/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for Fine entities.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.enums.FineStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FineRepository extends JpaRepository<Fine, Long> {

    Optional<Fine> findByFineId(String fineId);

    Optional<Fine> findByLoanLoanId(String loanId);

    List<Fine> findByLoanMemberMemberIdAndStatus(String memberId, FineStatus status);

    List<Fine> findByStatus(FineStatus status);
}
