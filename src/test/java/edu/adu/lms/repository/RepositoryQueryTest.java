/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies CRUD and derived query methods across all 7 Spring Data JPA repositories.
 */
package edu.adu.lms.repository;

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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RepositoryQueryTest {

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
    @DisplayName("All 7 repositories support CRUD and derived domain queries")
    void repositoriesSupportCrudAndDerivedQueries() {
        Book circulating = bookRepository.saveAndFlush(new Book(
                "9780000000040", "Circulating Book", null, List.of("Author A"), "Press",
                2021, "Computer Science", List.of("Algorithms"), 410, 400L,
                "https://covers.openlibrary.org/b/id/400-M.jpg", "/works/OL400W", false
        ));
        Book reference = bookRepository.saveAndFlush(new Book(
                "9780000000041", "Reference Encyclopedia", null, List.of("Editor B"), "Ref Press",
                2019, "History", List.of("Encyclopedias"), 950, 401L,
                "https://covers.openlibrary.org/b/id/401-M.jpg", "/works/OL401W", true
        ));

        BookCopy copy1 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9040", circulating, BookCopyStatus.LOANED));
        BookCopy copy2 = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9041", circulating, BookCopyStatus.RESERVED));
        BookCopy refCopy = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9042", reference, BookCopyStatus.AVAILABLE));

        Member student = memberRepository.saveAndFlush(new Member(
                "SYN-STU-9040", "Can", "Ozturk", "syn-stu-9040@synthetic.lms.local",
                MemberType.STUDENT, MemberStatus.ACTIVE, "Computer Engineering", LocalDate.of(2026, 9, 1)
        ));
        Member student2 = memberRepository.saveAndFlush(new Member(
                "SYN-STU-9041", "Deniz", "Aydin", "syn-stu-9041@synthetic.lms.local",
                MemberType.STUDENT, MemberStatus.ACTIVE, "Computer Engineering", LocalDate.of(2026, 9, 2)
        ));
        Librarian librarian = librarianRepository.saveAndFlush(new Librarian(
                "syn-lib-9040", "Synthetic Desk", "syn-lib-9040@synthetic.lms.local"
        ));

        Loan activeLoan = loanRepository.saveAndFlush(new Loan(
                "LOAN-9040", student, copy1, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
                null, LoanStatus.ACTIVE, 0, null, null, null
        ));
        Fine unpaidFine = fineRepository.saveAndFlush(new Fine(
                "FINE-9040", activeLoan, null, 6, new BigDecimal("1.50"),
                "TRY", FineStatus.UNPAID, LocalDate.of(2026, 11, 6), null
        ));

        Reservation res2 = reservationRepository.saveAndFlush(new Reservation(
                "RES-9041", student2, circulating, null, 2,
                ReservationStatus.WAITING, LocalDate.of(2026, 10, 3), null, null
        ));
        Reservation res1 = reservationRepository.saveAndFlush(new Reservation(
                "RES-9040", student, circulating, copy2, 1,
                ReservationStatus.READY, LocalDate.of(2026, 10, 2),
                LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 13)
        ));

        // BookRepository
        assertThat(bookRepository.findByIsbn13("9780000000040")).isPresent();
        assertThat(bookRepository.existsByIsbn13("9780000000041")).isTrue();
        assertThat(bookRepository.findByReferenceOnly(true)).extracting(Book::getIsbn13).containsExactly("9780000000041");

        // BookCopyRepository
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-9040")).isPresent();
        assertThat(bookCopyRepository.findByBookIsbn13("9780000000040")).hasSize(2);
        assertThat(bookCopyRepository.findByBookIsbn13AndStatus("9780000000040", BookCopyStatus.RESERVED))
                .extracting(BookCopy::getBarcode).containsExactly("LMS-COPY-9041");
        assertThat(bookCopyRepository.countByStatus(BookCopyStatus.AVAILABLE)).isEqualTo(1L);
        assertThat(refCopy.getStatus()).isEqualTo(BookCopyStatus.AVAILABLE);

        // MemberRepository
        assertThat(memberRepository.findByMemberId("SYN-STU-9040")).isPresent();
        assertThat(memberRepository.findByEmail("syn-stu-9040@synthetic.lms.local")).isPresent();
        assertThat(memberRepository.findByMemberType(MemberType.STUDENT)).hasSize(2);
        assertThat(memberRepository.findByStatus(MemberStatus.ACTIVE)).hasSize(2);

        // LibrarianRepository
        assertThat(librarianRepository.findByUsername("syn-lib-9040")).isPresent();
        assertThat(librarianRepository.findByEmail("syn-lib-9040@synthetic.lms.local")).isPresent();

        // LoanRepository
        assertThat(loanRepository.findByLoanId("LOAN-9040")).isPresent();
        assertThat(loanRepository.findByBookCopyBarcodeAndStatus("LMS-COPY-9040", LoanStatus.ACTIVE)).isPresent();
        assertThat(loanRepository.findByMemberMemberIdAndStatus("SYN-STU-9040", LoanStatus.ACTIVE)).hasSize(1);
        assertThat(loanRepository.findByStatus(LoanStatus.ACTIVE)).hasSize(1);

        // FineRepository
        assertThat(fineRepository.findByFineId(unpaidFine.getFineId())).isPresent();
        assertThat(fineRepository.findByLoanLoanId("LOAN-9040")).isPresent();
        assertThat(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-9040", FineStatus.UNPAID)).hasSize(1);
        assertThat(fineRepository.findByStatus(FineStatus.UNPAID)).hasSize(1);

        // ReservationRepository
        assertThat(reservationRepository.findByReservationId(res1.getReservationId())).isPresent();
        assertThat(reservationRepository.findByBookIsbn13OrderByQueuePositionAsc("9780000000040"))
                .extracting(Reservation::getReservationId).containsExactly(res1.getReservationId(), res2.getReservationId());
        assertThat(reservationRepository.findByMemberMemberId("SYN-STU-9040")).hasSize(1);
        assertThat(reservationRepository.findByMemberMemberId("SYN-STU-9041")).hasSize(1);
        assertThat(reservationRepository.findByStatus(ReservationStatus.READY)).hasSize(1);
        assertThat(reservationRepository.findByReadyCopyBarcode("LMS-COPY-9041")).isPresent();
        assertThat(librarian.getUsername()).isEqualTo("syn-lib-9040");
    }
}
