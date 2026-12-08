/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Integration tests for CopyLifecycleService covering registration, GoF transitions, manual guard, and counts (LMS-005 AC-c, AC-d, AC-e).
 */
package edu.adu.lms.admin;

import edu.adu.lms.catalog.BookDetail;
import edu.adu.lms.catalog.BookNotFoundException;
import edu.adu.lms.catalog.CatalogService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.state.IllegalCopyTransitionException;
import edu.adu.lms.repository.LoanRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_auth_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@Transactional
class CopyLifecycleServiceTest {

    @Autowired
    private BookAdminService bookAdminService;

    @Autowired
    private CopyLifecycleService copyLifecycleService;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private LoanRepository loanRepository;

    @Test
    @DisplayName("AC-c & AC-e: Registering copies defaults to AVAILABLE, rejects duplicate/invalid barcodes, and keeps counts accurate")
    void registerCopyAndKeepCountsAccurate() {
        Book book = createBook("9789999999007", "Copy Registration Title");

        BookCopy first = copyLifecycleService.registerCopy(book.getIsbn13(), "lms-copy-9501");
        assertThat(first.getBarcode()).isEqualTo("LMS-COPY-9501");
        assertThat(first.getStatus()).isEqualTo(BookCopyStatus.AVAILABLE);

        BookCopy second = copyLifecycleService.registerCopy(
                book.getIsbn13(), "LMS-COPY-9502", BookCopyStatus.MAINTENANCE);
        assertThat(second.getStatus()).isEqualTo(BookCopyStatus.MAINTENANCE);

        assertThat(copyLifecycleService.countCopiesForBook(book.getIsbn13())).isEqualTo(2);
        BookDetail detail = catalogService.getDetail(book.getIsbn13());
        assertThat(detail.totalCopies()).isEqualTo(2);
        assertThat(detail.availableCopies()).isEqualTo(1);
        assertThat(detail.countForStatus(BookCopyStatus.MAINTENANCE)).isEqualTo(1);

        assertThatThrownBy(() -> copyLifecycleService.registerCopy(book.getIsbn13(), "LMS-COPY-9501"))
                .isInstanceOf(DuplicateBarcodeException.class);

        assertThatThrownBy(() -> copyLifecycleService.registerCopy(book.getIsbn13(), "BAD-BARCODE"))
                .isInstanceOf(InvalidBarcodeException.class);

        assertThatThrownBy(() -> copyLifecycleService.registerCopy("9789999999090", "LMS-COPY-9503"))
                .isInstanceOf(BookNotFoundException.class);

        assertThatThrownBy(() -> copyLifecycleService.registerCopy(
                book.getIsbn13(), "LMS-COPY-9504", BookCopyStatus.LOANED))
                .isInstanceOf(IllegalCopyTransitionException.class);
    }

    @Test
    @DisplayName("AC-d: Service changeStatus enforces full GoF State machine while changeStatusManually blocks LOANED/RESERVED manipulation")
    void serviceEnforcesStateAndManualGuard() {
        Book book = createBook("9789999999014", "Lifecycle Enforcement Title");
        copyLifecycleService.registerCopy(book.getIsbn13(), "LMS-COPY-9601");

        // Manual transitions allowed: AVAILABLE <-> MAINTENANCE, -> LOST -> AVAILABLE
        assertThat(copyLifecycleService.changeStatusManually(
                book.getIsbn13(), "LMS-COPY-9601", BookCopyStatus.MAINTENANCE).getStatus())
                .isEqualTo(BookCopyStatus.MAINTENANCE);

        assertThat(copyLifecycleService.changeStatusManually(
                book.getIsbn13(), "LMS-COPY-9601", BookCopyStatus.LOST).getStatus())
                .isEqualTo(BookCopyStatus.LOST);

        assertThat(copyLifecycleService.changeStatusManually(
                book.getIsbn13(), "LMS-COPY-9601", BookCopyStatus.AVAILABLE).getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);

        // Manual endpoint guard rejects targeting LOANED or RESERVED
        assertThatThrownBy(() -> copyLifecycleService.changeStatusManually(
                book.getIsbn13(), "LMS-COPY-9601", BookCopyStatus.LOANED))
                .isInstanceOf(IllegalCopyTransitionException.class);
        assertThatThrownBy(() -> copyLifecycleService.changeStatusManually(
                book.getIsbn13(), "LMS-COPY-9601", BookCopyStatus.RESERVED))
                .isInstanceOf(IllegalCopyTransitionException.class);

        // Full GoF service supports circulation transition AVAILABLE -> LOANED
        BookCopy loaned = copyLifecycleService.changeStatus("LMS-COPY-9601", BookCopyStatus.LOANED);
        assertThat(loaned.getStatus()).isEqualTo(BookCopyStatus.LOANED);

        // Full GoF service rejects illegal LOANED -> MAINTENANCE
        assertThatThrownBy(() -> copyLifecycleService.changeStatus("LMS-COPY-9601", BookCopyStatus.MAINTENANCE))
                .isInstanceOf(IllegalCopyTransitionException.class)
                .hasMessageContaining("Cannot change copy LMS-COPY-9601 from LOANED to MAINTENANCE");

        // Manual endpoint guard rejects modifying a copy currently in LOANED or RESERVED state
        assertThatThrownBy(() -> copyLifecycleService.changeStatusManually(
                book.getIsbn13(), "LMS-COPY-9601", BookCopyStatus.AVAILABLE))
                .isInstanceOf(IllegalCopyTransitionException.class);
        assertThatThrownBy(() -> copyLifecycleService.changeStatusManually(
                book.getIsbn13(), "LMS-COPY-9601", BookCopyStatus.LOST))
                .isInstanceOf(IllegalCopyTransitionException.class);
    }

    @Test
    @DisplayName("REV-S1-001 (BR-017): Rejects manual LOST -> AVAILABLE when copy has a closed LOST loan while preserving GoF state transition")
    void revS1001RejectsManualLostToAvailableWhenClosedLostLoanExists() {
        Loan lostLoan = loanRepository.findByStatus(LoanStatus.LOST).stream().findFirst().orElseThrow();
        BookCopy lostCopy = lostLoan.getBookCopy();
        String barcode = lostCopy.getBarcode();
        String isbn13 = lostCopy.getBook().getIsbn13();

        assertThat(lostCopy.getStatus()).isEqualTo(BookCopyStatus.LOST);
        assertThat(copyLifecycleService.hasClosedLostLoan(barcode)).isTrue();
        assertThat(copyLifecycleService.allowedManualTargetsForCopy(barcode, BookCopyStatus.LOST)).isEmpty();

        assertThatThrownBy(() -> copyLifecycleService.changeStatusManually(
                isbn13, barcode, BookCopyStatus.AVAILABLE))
                .isInstanceOf(IllegalCopyTransitionException.class)
                .hasMessageContaining("BR-017");

        assertThat(copyLifecycleService.changeStatus(barcode, BookCopyStatus.AVAILABLE).getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
    }

    private Book createBook(String isbn13, String title) {
        BookForm form = new BookForm();
        form.setIsbn13(isbn13);
        form.setTitle(title);
        form.setAuthorsText("Test Author");
        form.setCategory("Computer Science");
        return bookAdminService.create(form);
    }
}
