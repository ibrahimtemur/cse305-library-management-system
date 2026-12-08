/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Application service for librarian Book CRUD and safe delete guard (LMS-005).
 */
package edu.adu.lms.admin;

import edu.adu.lms.catalog.BookNotFoundException;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookAdminService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;

    public BookAdminService(
            BookRepository bookRepository,
            BookCopyRepository bookCopyRepository,
            LoanRepository loanRepository,
            ReservationRepository reservationRepository
    ) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Book create(BookForm form) {
        if (form == null) {
            throw new IllegalArgumentException("Book form must not be null.");
        }
        String isbn13 = Isbn13Validator.validateAndNormalize(form.getIsbn13());
        if (bookRepository.existsByIsbn13(isbn13)) {
            throw new DuplicateIsbnException(isbn13);
        }

        String title = requireTrimmed(form.getTitle(), "Title is required.");
        String category = requireTrimmed(form.getCategory(), "Category is required.");
        List<String> authors = validateAuthors(form.parseAuthors());
        List<String> subjects = validateSubjects(form.parseSubjects());

        Book book = new Book(
                isbn13,
                title,
                trimToNull(form.getSubtitle()),
                authors,
                trimToNull(form.getPublisher()),
                form.getFirstPublishYear(),
                category,
                subjects,
                form.getPageCount(),
                null,
                null,
                trimToNull(form.getOpenLibraryWorkKey()),
                form.isReferenceOnly()
        );
        return bookRepository.saveAndFlush(book);
    }

    @Transactional
    public Book update(String isbn13, BookForm form) {
        if (form == null) {
            throw new IllegalArgumentException("Book form must not be null.");
        }
        Book book = findByIsbnOrThrow(isbn13);

        book.setTitle(requireTrimmed(form.getTitle(), "Title is required."));
        book.setSubtitle(trimToNull(form.getSubtitle()));
        book.setAuthors(validateAuthors(form.parseAuthors()));
        book.setPublisher(trimToNull(form.getPublisher()));
        book.setFirstPublishYear(form.getFirstPublishYear());
        book.setCategory(requireTrimmed(form.getCategory(), "Category is required."));
        book.setSubjects(validateSubjects(form.parseSubjects()));
        book.setPageCount(form.getPageCount());
        book.setOpenLibraryWorkKey(trimToNull(form.getOpenLibraryWorkKey()));
        book.setReferenceOnly(form.isReferenceOnly());

        return bookRepository.saveAndFlush(book);
    }

    @Transactional
    public void delete(String isbn13) {
        Book book = findByIsbnOrThrow(isbn13);
        String canonicalIsbn = book.getIsbn13();

        if (loanRepository.existsByBookCopyBookIsbn13AndStatus(canonicalIsbn, LoanStatus.ACTIVE)) {
            throw new BookDeletionNotAllowedException(
                    "Cannot delete book " + canonicalIsbn + ": active loans exist.");
        }
        if (loanRepository.existsByBookCopyBookIsbn13(canonicalIsbn)) {
            throw new BookDeletionNotAllowedException(
                    "Cannot delete book " + canonicalIsbn + ": historical loan records exist.");
        }
        if (reservationRepository.existsByBookIsbn13(canonicalIsbn)) {
            throw new BookDeletionNotAllowedException(
                    "Cannot delete book " + canonicalIsbn + ": reservations exist.");
        }
        if (bookCopyRepository.existsByBookIsbn13(canonicalIsbn)) {
            throw new BookDeletionNotAllowedException(
                    "Cannot delete book " + canonicalIsbn + ": physical copies are still registered.");
        }

        bookRepository.delete(book);
        bookRepository.flush();
    }

    @Transactional(readOnly = true)
    public Book getBookOrThrow(String isbn13) {
        Book book = findByIsbnOrThrow(isbn13);
        book.getAuthors().size();
        book.getSubjects().size();
        return book;
    }

    private Book findByIsbnOrThrow(String isbn13) {
        if (isbn13 == null || isbn13.isBlank()) {
            throw new BookNotFoundException(String.valueOf(isbn13));
        }
        String trimmed = isbn13.trim();
        return bookRepository.findByIsbn13(trimmed)
                .orElseThrow(() -> new BookNotFoundException(trimmed));
    }

    private static List<String> validateAuthors(List<String> authors) {
        if (authors.isEmpty() || authors.size() > 5) {
            throw new IllegalArgumentException("Between 1 and 5 authors are required.");
        }
        for (String author : authors) {
            if (author.length() > BookForm.MAX_AUTHOR_LENGTH) {
                throw new IllegalArgumentException(
                        "Each author name must not exceed " + BookForm.MAX_AUTHOR_LENGTH + " characters.");
            }
        }
        return authors;
    }

    private static List<String> validateSubjects(List<String> subjects) {
        for (String subject : subjects) {
            if (subject.length() > BookForm.MAX_SUBJECT_LENGTH) {
                throw new IllegalArgumentException(
                        "Each subject must not exceed " + BookForm.MAX_SUBJECT_LENGTH + " characters.");
            }
        }
        return subjects;
    }

    private static String requireTrimmed(String raw, String message) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return raw.trim();
    }

    private static String trimToNull(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
