/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for Librarian entities.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Librarian;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LibrarianRepository extends JpaRepository<Librarian, Long> {

    Optional<Librarian> findByUsername(String username);

    Optional<Librarian> findByUsernameIgnoreCase(String username);

    Optional<Librarian> findByEmail(String email);

    Optional<Librarian> findByEmailIgnoreCase(String email);
}
