/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies JPA field mappings, nullable fields, element collections, enum strings, and derived compensationAmount.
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EntityMappingTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Book persists ordered authors, subjects, nullable subtitle, and referenceOnly flag")
    void bookPersistsCollectionsAndNullableSubtitle() {
        Book book = new Book(
                "9780132350884",
                "Clean Code",
                null,
                List.of("Robert C. Martin", "Co-Author Example"),
                "Prentice Hall",
                2008,
                "Software Engineering",
                List.of("Agile software development", "Computer software"),
                464,
                123456L,
                "https://covers.openlibrary.org/b/id/123456-M.jpg",
                "/works/OL12345W",
                false
        );

        entityManager.persistAndFlush(book);
        entityManager.clear();

        Book reloaded = entityManager.find(Book.class, book.getId());
        assertThat(reloaded).isNotNull();
        assertThat(reloaded.getIsbn13()).isEqualTo("9780132350884");
        assertThat(reloaded.getSubtitle()).isNull();
        assertThat(reloaded.getAuthors()).containsExactly("Robert C. Martin", "Co-Author Example");
        assertThat(reloaded.getSubjects()).containsExactly("Agile software development", "Computer software");
        assertThat(reloaded.isReferenceOnly()).isFalse();
    }

    @Test
    @DisplayName("Enums are stored as STRING values and Librarian role defaults to ROLE_LIBRARIAN")
    void enumsStoredAsStringsAndLibrarianRoleDefaults() {
        Book book = entityManager.persistAndFlush(sampleBook("9780000000001", false));
        BookCopy copy = entityManager.persistAndFlush(new BookCopy("LMS-COPY-9001", book, BookCopyStatus.LOANED));
        Member member = entityManager.persistAndFlush(sampleMember("SYN-STU-9001", "syn-stu-9001@synthetic.lms.local"));
        Librarian librarian = entityManager.persistAndFlush(
                new Librarian("syn-lib-9001", "Synthetic Librarian", "syn-lib-9001@synthetic.lms.local")
        );
        Loan loan = entityManager.persistAndFlush(new Loan(
                "LOAN-9001",
                member,
                copy,
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 31),
                null,
                LoanStatus.ACTIVE,
                0,
                null,
                null,
                null
        ));
        Fine fine = entityManager.persistAndFlush(new Fine(
                "FINE-9001",
                loan,
                null,
                4,
                new BigDecimal("1.00"),
                "TRY",
                FineStatus.UNPAID,
                LocalDate.of(2026, 10, 22),
                null
        ));
        Reservation reservation = entityManager.persistAndFlush(new Reservation(
                "RES-9001",
                member,
                book,
                null,
                1,
                ReservationStatus.WAITING,
                LocalDate.of(2026, 10, 10),
                null,
                null
        ));

        entityManager.flush();
        entityManager.clear();

        assertThat(librarian.getRole()).isEqualTo("ROLE_LIBRARIAN");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT STATUS FROM BOOK_COPIES WHERE ID = ?", String.class, copy.getId()))
                .isEqualTo("LOANED");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT MEMBER_TYPE FROM MEMBERS WHERE ID = ?", String.class, member.getId()))
                .isEqualTo("STUDENT");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT STATUS FROM MEMBERS WHERE ID = ?", String.class, member.getId()))
                .isEqualTo("ACTIVE");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT STATUS FROM LOANS WHERE ID = ?", String.class, loan.getId()))
                .isEqualTo("ACTIVE");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT STATUS FROM FINES WHERE ID = ?", String.class, fine.getId()))
                .isEqualTo("UNPAID");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT STATUS FROM RESERVATIONS WHERE ID = ?", String.class, reservation.getId()))
                .isEqualTo("WAITING");
    }

    @Test
    @DisplayName("Loan computes derived compensationAmount = 2.00 * appraisedValue and keeps nullable lost fields")
    void loanComputesDerivedCompensationAmount() {
        Book book = entityManager.persistAndFlush(sampleBook("9780000000002", false));
        BookCopy copy = entityManager.persistAndFlush(new BookCopy("LMS-COPY-9002", book, BookCopyStatus.LOST));
        Member member = entityManager.persistAndFlush(sampleMember("SYN-STF-9002", "syn-stf-9002@synthetic.lms.local"));

        Loan lostLoanWithoutAppraisal = new Loan(
                "LOAN-9002",
                member,
                copy,
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 10, 1),
                null,
                LoanStatus.LOST,
                0,
                null,
                LocalDate.of(2026, 10, 15),
                null
        );
        assertThat(lostLoanWithoutAppraisal.getCompensationAmount()).isNull();

        lostLoanWithoutAppraisal.setAppraisedValue(new BigDecimal("125.50"));
        entityManager.persistAndFlush(lostLoanWithoutAppraisal);
        entityManager.clear();

        Loan reloaded = entityManager.find(Loan.class, lostLoanWithoutAppraisal.getId());
        assertThat(reloaded.getReturnDate()).isNull();
        assertThat(reloaded.getLostReportedOn()).isEqualTo(LocalDate.of(2026, 10, 15));
        assertThat(reloaded.getAppraisedValue()).isEqualByComparingTo("125.50");
        assertThat(reloaded.getCompensationAmount()).isEqualByComparingTo("251.00");
        assertThat(reloaded.getCompensationAmount().scale()).isEqualTo(2);
    }

    private Book sampleBook(String isbn13, boolean referenceOnly) {
        return new Book(
                isbn13,
                "Domain Modeling in Practice",
                "Synthetic Edition",
                List.of("Author One"),
                "ADU Press",
                2024,
                "Computer Science",
                List.of("Software Design"),
                320,
                999L,
                "https://covers.openlibrary.org/b/id/999-M.jpg",
                "/works/OL999W",
                referenceOnly
        );
    }

    private Member sampleMember(String memberId, String email) {
        return new Member(
                memberId,
                "Deniz",
                "Kaya",
                email,
                MemberType.STUDENT,
                MemberStatus.ACTIVE,
                "Computer Engineering",
                LocalDate.of(2026, 9, 15)
        );
    }
}
