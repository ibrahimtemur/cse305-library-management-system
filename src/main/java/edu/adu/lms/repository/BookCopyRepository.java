/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for BookCopy entities.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

    Optional<BookCopy> findByBarcode(String barcode);

    List<BookCopy> findByBookIsbn13(String isbn13);

    List<BookCopy> findByBookIsbn13AndStatus(String isbn13, BookCopyStatus status);

    long countByStatus(BookCopyStatus status);
}
