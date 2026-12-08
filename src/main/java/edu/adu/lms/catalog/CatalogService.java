/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Read-only catalog search and book detail service stub (LMS-004).
 */
package edu.adu.lms.catalog;

import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;

    public CatalogService(BookRepository bookRepository, BookCopyRepository bookCopyRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    public Page<BookSummary> search(CatalogSearchCriteria criteria) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public BookDetail getDetail(String isbn13) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public List<String> listCategories() {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public CatalogStats getCatalogStats() {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
