/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies all 8 HW01 associations (A1..A8), cardinalities, optional links, and Fine->Loan->Member traversal.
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
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class AssociationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FineRepository fineRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Test
    @DisplayName("A1..A8 associations persist and traverse Fine->Loan->Member and Reservation->BookCopy")
    void allEightAssociationsPersistAndTraverse() {
        Book book = entityManager.persistAndFlush(sampleBook("9780000000010"));
        BookCopy copy1 = entityManager.persistAndFlush(new BookCopy("LMS-COPY-9010", book, BookCopyStatus.AVAILABLE));
        BookCopy copy2 = entityManager.persistAndFlush(new BookCopy("LMS-COPY-9011", book, BookCopyStatus.RESERVED));
        Member member = entityManager.persistAndFlush(sampleMember("SYN-STU-9010", "syn-stu-9010@synthetic.lms.local"));
        Member member2 = entityManager.persistAndFlush(sampleMember("SYN-STU-9019", "syn-stu-9019@synthetic.lms.local"));
        Librarian librarian = entityManager.persistAndFlush(new Librarian("syn-lib-9010", "Lib Ten", "syn-lib-9010@synthetic.lms.local"));

        Loan loan = entityManager.persistAndFlush(new Loan(
                "LOAN-9010", member, copy1,
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 5), LoanStatus.RETURNED, 0, null, null, null
        ));
        Fine fine = entityManager.persistAndFlush(new Fine(
                "FINE-9010", loan, librarian, 4, new BigDecimal("1.00"),
                "TRY", FineStatus.PAID, LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 6)
        ));
        Reservation readyReservation = entityManager.persistAndFlush(new Reservation(
                "RES-9010", member, book, copy2, 1,
                ReservationStatus.READY, LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 8)
        ));
        Reservation waitingReservation = entityManager.persistAndFlush(new Reservation(
                "RES-9011", member2, book, null, 2,
                ReservationStatus.WAITING, LocalDate.of(2026, 10, 2), null, null
        ));

        entityManager.clear();

        Fine loadedFine = fineRepository.findByFineId(fine.getFineId()).orElseThrow();
        assertThat(loadedFine.getLoan().getLoanId()).isEqualTo("LOAN-9010");
        assertThat(loadedFine.getLoan().getMember().getMemberId()).isEqualTo("SYN-STU-9010");
        assertThat(loadedFine.getSettledBy().getUsername()).isEqualTo("syn-lib-9010");

        Reservation loadedReady = reservationRepository.findByReservationId(readyReservation.getReservationId()).orElseThrow();
        assertThat(loadedReady.getReadyCopy().getBarcode()).isEqualTo("LMS-COPY-9011");
        assertThat(loadedReady.getBook().getIsbn13()).isEqualTo("9780000000010");

        Reservation loadedWaiting = reservationRepository.findByReservationId(waitingReservation.getReservationId()).orElseThrow();
        assertThat(loadedWaiting.getReadyCopy()).isNull();
    }

    @Test
    @DisplayName("A4 rejects a second Fine for the same Loan")
    void secondFineForSameLoanIsRejected() {
        Book book = entityManager.persistAndFlush(sampleBook("9780000000011"));
        BookCopy copy = entityManager.persistAndFlush(new BookCopy("LMS-COPY-9012", book, BookCopyStatus.AVAILABLE));
        Member member = entityManager.persistAndFlush(sampleMember("SYN-STU-9011", "syn-stu-9011@synthetic.lms.local"));
        Loan loan = entityManager.persistAndFlush(new Loan(
                "LOAN-9011", member, copy,
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 5), LoanStatus.RETURNED, 0, null, null, null
        ));

        fineRepository.saveAndFlush(new Fine(
                "FINE-9011", loan, null, 4, new BigDecimal("1.00"),
                "TRY", FineStatus.UNPAID, LocalDate.of(2026, 10, 5), null
        ));

        Fine duplicateLoanFine = new Fine(
                "FINE-9012", loan, null, 4, new BigDecimal("1.00"),
                "TRY", FineStatus.UNPAID, LocalDate.of(2026, 10, 5), null
        );

        assertThatThrownBy(() -> fineRepository.saveAndFlush(duplicateLoanFine))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("A8 allows multiple WAITING reservations with null readyCopy but rejects two READY reservations holding the same copy")
    void readyCopyCanOnlyBeHeldByOneReservation() {
        Book book = entityManager.persistAndFlush(sampleBook("9780000000012"));
        BookCopy copy = entityManager.persistAndFlush(new BookCopy("LMS-COPY-9013", book, BookCopyStatus.RESERVED));
        Member m1 = entityManager.persistAndFlush(sampleMember("SYN-STU-9012", "syn-stu-9012@synthetic.lms.local"));
        Member m2 = entityManager.persistAndFlush(sampleMember("SYN-STU-9013", "syn-stu-9013@synthetic.lms.local"));
        Member m3 = entityManager.persistAndFlush(sampleMember("SYN-STU-9014", "syn-stu-9014@synthetic.lms.local"));
        Member m4 = entityManager.persistAndFlush(sampleMember("SYN-STU-9015", "syn-stu-9015@synthetic.lms.local"));

        reservationRepository.saveAndFlush(new Reservation(
                "RES-9012", m1, book, null, 1,
                ReservationStatus.WAITING, LocalDate.of(2026, 10, 1), null, null
        ));
        reservationRepository.saveAndFlush(new Reservation(
                "RES-9013", m2, book, null, 2,
                ReservationStatus.WAITING, LocalDate.of(2026, 10, 2), null, null
        ));
        reservationRepository.saveAndFlush(new Reservation(
                "RES-9014", m4, book, copy, 3,
                ReservationStatus.READY, LocalDate.of(2026, 10, 3),
                LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 8)
        ));

        Reservation conflictingReady = new Reservation(
                "RES-9015", m3, book, copy, 4,
                ReservationStatus.READY, LocalDate.of(2026, 10, 4),
                LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 8)
        );

        assertThatThrownBy(() -> reservationRepository.saveAndFlush(conflictingReady))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Book sampleBook(String isbn13) {
        return new Book(
                isbn13, "Test Book", null, List.of("Author"), "Publisher",
                2025, "Programming", List.of("Java"), 200, 100L,
                "https://covers.openlibrary.org/b/id/100-M.jpg", "/works/OL100W", false
        );
    }

    private Member sampleMember(String memberId, String email) {
        return new Member(
                memberId, "Ece", "Yilmaz", email,
                MemberType.ACADEMIC_STAFF, MemberStatus.ACTIVE, "Software", LocalDate.of(2026, 9, 1)
        );
    }
}
