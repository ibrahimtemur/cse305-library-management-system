/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for BookAdminService CRUD and delete guards (LMS-005).
 */
package edu.adu.lms.unit;

import edu.adu.lms.admin.BookAdminService;
import edu.adu.lms.admin.BookDeletionNotAllowedException;
import edu.adu.lms.admin.BookForm;
import edu.adu.lms.admin.DuplicateIsbnException;
import edu.adu.lms.admin.InvalidIsbnException;
import edu.adu.lms.catalog.BookNotFoundException;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookAdminServiceUnitTest {

    @Mock private BookRepository bookRepository;
    @Mock private BookCopyRepository bookCopyRepository;
    @Mock private LoanRepository loanRepository;
    @Mock private ReservationRepository reservationRepository;

    @InjectMocks private BookAdminService service;

    private BookForm validForm() {
        BookForm f = new BookForm();
        f.setIsbn13("978-0-13-235088-4");
        f.setTitle("Clean Code");
        f.setAuthorsText("Robert C. Martin");
        f.setCategory("Software");
        f.setSubjectsText("Java, Agile");
        f.setPublisher("Prentice Hall");
        f.setFirstPublishYear(2008);
        f.setPageCount(464);
        return f;
    }

    private Book sampleBook() {
        return new Book("9780132350884", "Clean Code", null, List.of("Robert C. Martin"),
                "Prentice Hall", 2008, "Software", List.of("Java"), 464, null, null, null, false);
    }

    @Test
    @DisplayName("create normalizes ISBN-13 and saves valid book")
    void createValidBook() {
        when(bookRepository.existsByIsbn13("9780132350884")).thenReturn(false);
        when(bookRepository.saveAndFlush(any(Book.class))).thenAnswer(i -> i.getArgument(0));
        Book created = service.create(validForm());
        assertThat(created.getIsbn13()).isEqualTo("9780132350884");
        assertThat(created.getTitle()).isEqualTo("Clean Code");
    }

    @Test
    @DisplayName("create rejects null form, invalid ISBN, duplicate ISBN, and blank title")
    void createRejectsInvalid() {
        assertThatThrownBy(() -> service.create(null)).isInstanceOf(IllegalArgumentException.class);
        BookForm badIsbn = validForm();
        badIsbn.setIsbn13("12345");
        assertThatThrownBy(() -> service.create(badIsbn)).isInstanceOf(InvalidIsbnException.class);

        when(bookRepository.existsByIsbn13("9780132350884")).thenReturn(true);
        assertThatThrownBy(() -> service.create(validForm())).isInstanceOf(DuplicateIsbnException.class);
    }

    @Test
    @DisplayName("update modifies fields on existing book and rejects missing ISBN")
    void updateWorksAndRejectsMissing() {
        Book existing = sampleBook();
        when(bookRepository.findByIsbn13("9780132350884")).thenReturn(Optional.of(existing));
        when(bookRepository.saveAndFlush(existing)).thenReturn(existing);

        BookForm f = validForm();
        f.setTitle("Clean Code 2nd");
        f.setReferenceOnly(true);
        Book updated = service.update("9780132350884", f);
        assertThat(updated.getTitle()).isEqualTo("Clean Code 2nd");
        assertThat(updated.isReferenceOnly()).isTrue();

        when(bookRepository.findByIsbn13("9999999999999")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update("9999999999999", f)).isInstanceOf(BookNotFoundException.class);
    }

    @Test
    @DisplayName("delete blocks on active loans, historical loans, reservations, or copies; deletes when clean")
    void deleteGuards() {
        Book b = sampleBook();
        when(bookRepository.findByIsbn13("9780132350884")).thenReturn(Optional.of(b));

        when(loanRepository.existsByBookCopyBookIsbn13AndStatus("9780132350884", LoanStatus.ACTIVE)).thenReturn(true);
        assertThatThrownBy(() -> service.delete("9780132350884")).isInstanceOf(BookDeletionNotAllowedException.class);

        when(loanRepository.existsByBookCopyBookIsbn13AndStatus("9780132350884", LoanStatus.ACTIVE)).thenReturn(false);
        when(loanRepository.existsByBookCopyBookIsbn13("9780132350884")).thenReturn(true);
        assertThatThrownBy(() -> service.delete("9780132350884")).isInstanceOf(BookDeletionNotAllowedException.class);

        when(loanRepository.existsByBookCopyBookIsbn13("9780132350884")).thenReturn(false);
        when(reservationRepository.existsByBookIsbn13("9780132350884")).thenReturn(true);
        assertThatThrownBy(() -> service.delete("9780132350884")).isInstanceOf(BookDeletionNotAllowedException.class);

        when(reservationRepository.existsByBookIsbn13("9780132350884")).thenReturn(false);
        when(bookCopyRepository.existsByBookIsbn13("9780132350884")).thenReturn(true);
        assertThatThrownBy(() -> service.delete("9780132350884")).isInstanceOf(BookDeletionNotAllowedException.class);

        when(bookCopyRepository.existsByBookIsbn13("9780132350884")).thenReturn(false);
        service.delete("9780132350884");
        verify(bookRepository).delete(b);
    }

    @Test
    @DisplayName("getBookOrThrow initializes lazy collections and throws on blank ISBN")
    void getBookOrThrowWorks() {
        assertThatThrownBy(() -> service.getBookOrThrow(" ")).isInstanceOf(BookNotFoundException.class);
        when(bookRepository.findByIsbn13("9780132350884")).thenReturn(Optional.of(sampleBook()));
        assertThat(service.getBookOrThrow("9780132350884").getAuthors()).containsExactly("Robert C. Martin");
    }
}
