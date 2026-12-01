/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies unique natural keys and non-null column constraints across domain entities.
 */
package edu.adu.lms.persistence;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class ConstraintTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LibrarianRepository librarianRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private FineRepository fineRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Test
    @DisplayName("Duplicate Book isbn13 is rejected")
    void duplicateIsbn13Rejected() {
        bookRepository.saveAndFlush(sampleBook("9780000000020"));
        assertThatThrownBy(() -> bookRepository.saveAndFlush(sampleBook("9780000000020")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Duplicate BookCopy barcode is rejected")
    void duplicateBarcodeRejected() {
        Book book = bookRepository.saveAndFlush(sampleBook("9780000000021"));
        bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9020", book, BookCopyStatus.AVAILABLE));
        assertThatThrownBy(() -> bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9020", book, BookCopyStatus.AVAILABLE)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Duplicate Member memberId and email are rejected")
    void duplicateMemberKeysRejected() {
        memberRepository.saveAndFlush(sampleMember("SYN-STU-9020", "syn-stu-9020@synthetic.lms.local"));
        assertThatThrownBy(() -> memberRepository.saveAndFlush(
                sampleMember("SYN-STU-9020", "syn-stu-9021@synthetic.lms.local")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Duplicate Member email is rejected")
    void duplicateMemberEmailRejected() {
        memberRepository.saveAndFlush(sampleMember("SYN-STU-9022", "syn-stu-dup@synthetic.lms.local"));
        assertThatThrownBy(() -> memberRepository.saveAndFlush(
                sampleMember("SYN-STU-9023", "syn-stu-dup@synthetic.lms.local")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Duplicate Librarian username is rejected")
    void duplicateLibrarianUsernameRejected() {
        librarianRepository.saveAndFlush(new Librarian("syn-lib-9020", "Lib A", "syn-lib-9020@synthetic.lms.local"));
        assertThatThrownBy(() -> librarianRepository.saveAndFlush(
                new Librarian("syn-lib-9020", "Lib B", "syn-lib-9021@synthetic.lms.local")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Duplicate Loan loanId is rejected")
    void duplicateLoanIdRejected() {
        Book book = bookRepository.saveAndFlush(sampleBook("9780000000022"));
        BookCopy copy1 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9021", book, BookCopyStatus.AVAILABLE));
        BookCopy copy2 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9022", book, BookCopyStatus.AVAILABLE));
        Member member = memberRepository.saveAndFlush(sampleMember("SYN-STU-9024", "syn-stu-9024@synthetic.lms.local"));

        loanRepository.saveAndFlush(new Loan(
                "LOAN-9020", member, copy1, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 2), LoanStatus.RETURNED, 0, null, null, null
        ));
        assertThatThrownBy(() -> loanRepository.saveAndFlush(new Loan(
                "LOAN-9020", member, copy2, LocalDate.of(2026, 9, 2), LocalDate.of(2026, 10, 2),
                LocalDate.of(2026, 10, 3), LoanStatus.RETURNED, 0, null, null, null
        ))).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Duplicate Fine fineId is rejected")
    void duplicateFineIdRejected() {
        Book book = bookRepository.saveAndFlush(sampleBook("9780000000023"));
        BookCopy copy = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9023", book, BookCopyStatus.AVAILABLE));
        Member member = memberRepository.saveAndFlush(sampleMember("SYN-STU-9025", "syn-stu-9025@synthetic.lms.local"));
        Loan loan1 = loanRepository.saveAndFlush(new Loan(
                "LOAN-9021", member, copy, LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31),
                LocalDate.of(2026, 9, 2), LoanStatus.RETURNED, 0, null, null, null
        ));
        Loan loan2 = loanRepository.saveAndFlush(new Loan(
                "LOAN-9022", member, copy, LocalDate.of(2026, 9, 3), LocalDate.of(2026, 10, 3),
                LocalDate.of(2026, 10, 5), LoanStatus.RETURNED, 0, null, null, null
        ));

        fineRepository.saveAndFlush(new Fine(
                "FINE-9020", loan1, null, 2, new BigDecimal("0.50"),
                "TRY", FineStatus.UNPAID, LocalDate.of(2026, 9, 2), null
        ));
        assertThatThrownBy(() -> fineRepository.saveAndFlush(new Fine(
                "FINE-9020", loan2, null, 2, new BigDecimal("0.50"),
                "TRY", FineStatus.UNPAID, LocalDate.of(2026, 10, 5), null
        ))).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Duplicate Reservation reservationId is rejected")
    void duplicateReservationIdRejected() {
        Book book = bookRepository.saveAndFlush(sampleBook("9780000000025"));
        Member member = memberRepository.saveAndFlush(sampleMember("SYN-STU-9026", "syn-stu-9026@synthetic.lms.local"));

        reservationRepository.saveAndFlush(new Reservation(
                "RES-9020", member, book, null, 1,
                ReservationStatus.WAITING, LocalDate.of(2026, 10, 1), null, null
        ));
        assertThatThrownBy(() -> reservationRepository.saveAndFlush(new Reservation(
                "RES-9020", member, book, null, 2,
                ReservationStatus.WAITING, LocalDate.of(2026, 10, 2), null, null
        ))).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Null required fields are rejected by non-null constraints")
    void nullRequiredFieldsAreRejected() {
        assertThatThrownBy(() -> bookRepository.saveAndFlush(new Book(
                null, "Missing ISBN", null, List.of("A"), "P", 2020, "C", List.of("S"),
                100, 1L, "https://example.org", "/works/OL1W", false
        ))).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Null BookCopy book association is rejected")
    void nullBookCopyBookIsRejected() {
        assertThatThrownBy(() -> bookCopyRepository.saveAndFlush(
                new BookCopy("LMS-COPY-9099", null, BookCopyStatus.AVAILABLE)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Null Loan member or bookCopy is rejected")
    void nullLoanRelationsRejected() {
        Book book = bookRepository.saveAndFlush(sampleBook("9780000000024"));
        BookCopy copy = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9024", book, BookCopyStatus.AVAILABLE));
        assertThatThrownBy(() -> loanRepository.saveAndFlush(new Loan(
                "LOAN-9024", null, copy, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
                null, LoanStatus.ACTIVE, 0, null, null, null
        ))).isInstanceOf(DataIntegrityViolationException.class);
    }

    private Book sampleBook(String isbn13) {
        return new Book(
                isbn13, "Constraint Book", null, List.of("Author"), "Publisher",
                2024, "Computer Science", List.of("Databases"), 250, 200L,
                "https://covers.openlibrary.org/b/id/200-M.jpg", "/works/OL200W", false
        );
    }

    private Member sampleMember(String memberId, String email) {
        return new Member(
                memberId, "Ali", "Demir", email,
                MemberType.ADMINISTRATIVE_STAFF, MemberStatus.ACTIVE, "Library Services", LocalDate.of(2026, 9, 1)
        );
    }
}
