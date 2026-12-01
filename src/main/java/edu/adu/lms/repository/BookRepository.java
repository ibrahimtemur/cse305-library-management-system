/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for Book entities.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn13(String isbn13);

    boolean existsByIsbn13(String isbn13);

    List<Book> findByReferenceOnly(boolean referenceOnly);
}
