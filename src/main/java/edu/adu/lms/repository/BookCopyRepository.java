/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for BookCopy entities.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

    Optional<BookCopy> findByBarcode(String barcode);

    List<BookCopy> findByBookIsbn13(String isbn13);

    List<BookCopy> findByBookIsbn13OrderByBarcodeAsc(String isbn13);

    List<BookCopy> findByBookIsbn13AndStatus(String isbn13, BookCopyStatus status);

    long countByStatus(BookCopyStatus status);

    boolean existsByBarcode(String barcode);

    boolean existsByBookIsbn13(String isbn13);

    long countByBookIsbn13(String isbn13);

    long countByBookIsbn13AndStatus(String isbn13, BookCopyStatus status);

    @Query("SELECT c.book.id, c.status, COUNT(c) FROM BookCopy c WHERE c.book.id IN :bookIds GROUP BY c.book.id, c.status")
    List<Object[]> countCopiesByBookIdsAndStatus(@Param("bookIds") List<Long> bookIds);

    @Query("SELECT bc.book.isbn13 FROM BookCopy bc WHERE bc.barcode = :barcode")
    Optional<String> findBookIsbn13ByBarcode(@Param("barcode") String barcode);
}
