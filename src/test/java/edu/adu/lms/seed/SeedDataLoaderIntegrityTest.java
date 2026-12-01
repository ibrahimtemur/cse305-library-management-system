/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies foreign-key integrity and domain state invariants across loaded Seed v2 entities.
 */
package edu.adu.lms.seed;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "spring.datasource.url=jdbc:h2:mem:lms_seed_integrity;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class SeedDataLoaderIntegrityTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private FineRepository fineRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Test
    @Transactional(readOnly = true)
    @DisplayName("AC-1: Enforces foreign-key references and cross-entity copy/loan/fine/reservation invariants")
    void enforcesForeignKeysAndCrossEntityInvariants() {
        List<BookCopy> allCopies = bookCopyRepository.findAll();
        assertThat(allCopies).allSatisfy(copy -> {
            assertThat(copy.getBook()).isNotNull();
            assertThat(copy.getBook().getId()).isNotNull();
        });

        List<Book> referenceBooks = bookRepository.findByReferenceOnly(true);
        assertThat(referenceBooks).hasSize(3);
        int referenceCopyCount = 0;
        for (Book refBook : referenceBooks) {
            List<BookCopy> refCopies = bookCopyRepository.findByBookIsbn13(refBook.getIsbn13());
            assertThat(refCopies).isNotEmpty();
            assertThat(refCopies).allSatisfy(copy -> assertThat(copy.getStatus()).isEqualTo(BookCopyStatus.AVAILABLE));
            referenceCopyCount += refCopies.size();
        }
        assertThat(referenceCopyCount).isEqualTo(4);

        Set<String> loanedCopyBarcodes = allCopies.stream()
                .filter(c -> c.getStatus() == BookCopyStatus.LOANED)
                .map(BookCopy::getBarcode)
                .collect(Collectors.toSet());
        Set<String> activeLoanBarcodes = loanRepository.findByStatus(LoanStatus.ACTIVE).stream()
                .map(l -> l.getBookCopy().getBarcode())
                .collect(Collectors.toSet());
        assertThat(loanedCopyBarcodes).containsExactlyInAnyOrderElementsOf(activeLoanBarcodes);

        Set<String> lostCopyBarcodes = allCopies.stream()
                .filter(c -> c.getStatus() == BookCopyStatus.LOST)
                .map(BookCopy::getBarcode)
                .collect(Collectors.toSet());
        Set<String> lostLoanBarcodes = loanRepository.findByStatus(LoanStatus.LOST).stream()
                .map(l -> l.getBookCopy().getBarcode())
                .collect(Collectors.toSet());
        assertThat(lostCopyBarcodes).containsExactlyInAnyOrderElementsOf(lostLoanBarcodes);

        Set<String> reservedCopyBarcodes = allCopies.stream()
                .filter(c -> c.getStatus() == BookCopyStatus.RESERVED)
                .map(BookCopy::getBarcode)
                .collect(Collectors.toSet());
        List<Reservation> readyReservations = reservationRepository.findByStatus(ReservationStatus.READY);
        Set<String> readyReservationBarcodes = readyReservations.stream()
                .map(r -> r.getReadyCopy().getBarcode())
                .collect(Collectors.toSet());
        assertThat(reservedCopyBarcodes).containsExactlyInAnyOrderElementsOf(readyReservationBarcodes);

        for (Loan loan : loanRepository.findAll()) {
            assertThat(loan.getMember()).isNotNull();
            assertThat(loan.getBookCopy()).isNotNull();
        }

        for (Fine fine : fineRepository.findAll()) {
            assertThat(fine.getLoan()).isNotNull();
            if (fine.getStatus() == FineStatus.UNPAID) {
                assertThat(fine.getSettledBy()).isNull();
                assertThat(fine.getSettledOn()).isNull();
            } else {
                assertThat(fine.getSettledBy()).isNotNull();
                assertThat(fine.getSettledOn()).isNotNull();
            }
        }

        for (Reservation reservation : reservationRepository.findAll()) {
            assertThat(reservation.getBook()).isNotNull();
            assertThat(reservation.getMember()).isNotNull();
            if (reservation.getStatus() == ReservationStatus.READY) {
                assertThat(reservation.getReadyCopy()).isNotNull();
                assertThat(reservation.getReadyOn()).isNotNull();
                assertThat(reservation.getHoldUntil()).isNotNull();
            } else {
                assertThat(reservation.getReadyCopy()).isNull();
                assertThat(reservation.getReadyOn()).isNull();
                assertThat(reservation.getHoldUntil()).isNull();
            }
        }
    }
}
