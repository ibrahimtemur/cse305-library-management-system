/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Integration tests for BookAdminService CRUD, ISBN validation/uniqueness, and safe delete guard (LMS-005 AC-a, AC-b).
 */
package edu.adu.lms.admin;

import edu.adu.lms.catalog.BookNotFoundException;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_auth_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@Transactional
class BookAdminServiceTest {

    @Autowired
    private BookAdminService bookAdminService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Test
    @DisplayName("AC-a: Create and update book persists metadata and referenceOnly flag while keeping ISBN-13 immutable")
    void createAndUpdateBookPersistsMetadataAndReferenceOnly() {
        BookForm createForm = validForm("978-9-99-999900-7", "Clean Domain Architecture", true);
        Book created = bookAdminService.create(createForm);

        assertThat(created.getIsbn13()).isEqualTo("9789999999007");
        assertThat(created.getTitle()).isEqualTo("Clean Domain Architecture");
        assertThat(created.getAuthors()).containsExactly("Robert C. Martin", "Ada Lovelace");
        assertThat(created.isReferenceOnly()).isTrue();

        BookForm updateForm = validForm("9780000000000", "Clean Domain Architecture (2nd Ed)", false);
        updateForm.setPublisher("ADU Press");
        updateForm.setFirstPublishYear(2026);
        Book updated = bookAdminService.update("9789999999007", updateForm);

        assertThat(updated.getIsbn13()).isEqualTo("9789999999007");
        assertThat(updated.getTitle()).isEqualTo("Clean Domain Architecture (2nd Ed)");
        assertThat(updated.getPublisher()).isEqualTo("ADU Press");
        assertThat(updated.getFirstPublishYear()).isEqualTo(2026);
        assertThat(updated.isReferenceOnly()).isFalse();
    }

    @Test
    @DisplayName("AC-a: Reject duplicate ISBN-13 and invalid ISBN-13 checksum")
    void rejectDuplicateAndInvalidIsbn() {
        bookAdminService.create(validForm("9789999999014", "First Book", false));

        assertThatThrownBy(() -> bookAdminService.create(validForm("9789999999014", "Duplicate Book", false)))
                .isInstanceOf(DuplicateIsbnException.class)
                .hasMessageContaining("9789999999014");

        assertThatThrownBy(() -> bookAdminService.create(validForm("9789999999015", "Bad Checksum", false)))
                .isInstanceOf(InvalidIsbnException.class);
    }

    @Test
    @DisplayName("AC-b: Safe delete guard rejects books with active loans, reservations, or physical copies")
    void safeDeleteGuardRejectsBooksWithCopiesLoansOrReservations() {
        Member member = memberRepository.findAll().stream().findFirst().orElseThrow();

        // 1. Book with physical copy (AVAILABLE, no loan) -> rejected
        Book withCopy = bookAdminService.create(validForm("9789999999021", "Book With Copy", false));
        BookCopy copy = bookCopyRepository.saveAndFlush(
                new BookCopy("LMS-COPY-9921", withCopy, BookCopyStatus.AVAILABLE));

        assertThatThrownBy(() -> bookAdminService.delete("9789999999021"))
                .isInstanceOf(BookDeletionNotAllowedException.class);

        // 2. Book with active loan -> rejected
        Book withLoan = bookAdminService.create(validForm("9789999999038", "Book With Active Loan", false));
        BookCopy loanedCopy = bookCopyRepository.saveAndFlush(
                new BookCopy("LMS-COPY-9938", withLoan, BookCopyStatus.LOANED));
        loanRepository.saveAndFlush(new Loan(
                "LOAN-TEST-9938",
                member,
                loanedCopy,
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                null,
                LoanStatus.ACTIVE,
                0,
                null,
                null,
                null
        ));

        assertThatThrownBy(() -> bookAdminService.delete("9789999999038"))
                .isInstanceOf(BookDeletionNotAllowedException.class);

        // 3. Book with reservation -> rejected
        Book withReservation = bookAdminService.create(validForm("9789999999045", "Book With Reservation", false));
        reservationRepository.saveAndFlush(new Reservation(
                "RES-TEST-9945",
                member,
                withReservation,
                null,
                1,
                ReservationStatus.WAITING,
                LocalDate.now(),
                null,
                null
        ));

        assertThatThrownBy(() -> bookAdminService.delete("9789999999045"))
                .isInstanceOf(BookDeletionNotAllowedException.class);

        // Keep unused copy variable referenced cleanly
        assertThat(copy.getBarcode()).isEqualTo("LMS-COPY-9921");
    }

    @Test
    @DisplayName("AC-b: Book with zero copies, zero loans, and zero reservations can be deleted")
    void deleteSucceedsWhenBookHasNoCopiesLoansOrReservations() {
        bookAdminService.create(validForm("9789999999007", "Removable Book", false));
        assertThat(bookRepository.existsByIsbn13("9789999999007")).isTrue();

        bookAdminService.delete("9789999999007");

        assertThat(bookRepository.existsByIsbn13("9789999999007")).isFalse();
        assertThatThrownBy(() -> bookAdminService.delete("9789999999007"))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    @DisplayName("REV-S1-002: Rejects parsed author or subject entries exceeding 128 characters on create and update")
    void revS1002RejectsAuthorOrSubjectExceeding128CharactersOnCreateAndUpdate() {
        String maxAuthor = "A".repeat(128);
        String maxSubject = "S".repeat(128);
        String oversizedAuthor = "A".repeat(129);
        String oversizedSubject = "S".repeat(129);

        BookForm badAuthorCreate = validForm("9789999999052", "Bad Author Book", false);
        badAuthorCreate.setAuthorsText(oversizedAuthor);
        assertThatThrownBy(() -> bookAdminService.create(badAuthorCreate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("128");

        BookForm badSubjectCreate = validForm("9789999999052", "Bad Subject Book", false);
        badSubjectCreate.setSubjectsText(oversizedSubject);
        assertThatThrownBy(() -> bookAdminService.create(badSubjectCreate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("128");

        BookForm boundaryForm = validForm("9789999999052", "Boundary Metadata Book", false);
        boundaryForm.setAuthorsText(maxAuthor);
        boundaryForm.setSubjectsText(maxSubject);
        Book created = bookAdminService.create(boundaryForm);
        assertThat(created.getAuthors()).containsExactly(maxAuthor);
        assertThat(created.getSubjects()).containsExactly(maxSubject);

        BookForm badAuthorUpdate = validForm("9789999999052", "Updated Title", false);
        badAuthorUpdate.setAuthorsText("Valid Author, " + oversizedAuthor);
        assertThatThrownBy(() -> bookAdminService.update("9789999999052", badAuthorUpdate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("128");

        BookForm badSubjectUpdate = validForm("9789999999052", "Updated Title", false);
        badSubjectUpdate.setSubjectsText("Valid Subject, " + oversizedSubject);
        assertThatThrownBy(() -> bookAdminService.update("9789999999052", badSubjectUpdate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("128");
    }

    private static BookForm validForm(String isbn13, String title, boolean referenceOnly) {
        BookForm form = new BookForm();
        form.setIsbn13(isbn13);
        form.setTitle(title);
        form.setSubtitle("Test Subtitle");
        form.setAuthorsText("Robert C. Martin, Ada Lovelace");
        form.setPublisher("Synthetic Press");
        form.setFirstPublishYear(2024);
        form.setCategory("Computer Science");
        form.setSubjectsText("Software Engineering, Design Patterns");
        form.setPageCount(320);
        form.setOpenLibraryWorkKey("/works/OL99999W");
        form.setReferenceOnly(referenceOnly);
        return form;
    }
}
