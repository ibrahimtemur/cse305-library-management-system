/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for CopyLifecycleService barcode validation and GoF State transition guards (LMS-005, BR-017).
 */
package edu.adu.lms.unit;

import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.admin.CopyNotFoundException;
import edu.adu.lms.admin.DuplicateBarcodeException;
import edu.adu.lms.admin.InvalidBarcodeException;
import edu.adu.lms.catalog.BookNotFoundException;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.state.IllegalCopyTransitionException;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.LoanRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CopyLifecycleServiceUnitTest {

    @Mock private BookRepository bookRepository;
    @Mock private BookCopyRepository bookCopyRepository;
    @Mock private LoanRepository loanRepository;

    @InjectMocks private CopyLifecycleService service;

    private Book book() {
        return new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
    }

    @Test
    @DisplayName("registerCopy normalizes barcode and saves AVAILABLE or MAINTENANCE copy")
    void registerCopyValid() {
        when(bookCopyRepository.existsByBarcode("LMS-COPY-9001")).thenReturn(false);
        when(bookRepository.findByIsbn13("9780132350884")).thenReturn(Optional.of(book()));
        when(bookCopyRepository.saveAndFlush(any(BookCopy.class))).thenAnswer(i -> i.getArgument(0));

        BookCopy c = service.registerCopy("9780132350884", "lms-copy-9001");
        assertThat(c.getBarcode()).isEqualTo("LMS-COPY-9001");
        assertThat(c.getStatus()).isEqualTo(BookCopyStatus.AVAILABLE);
    }

    @Test
    @DisplayName("registerCopy rejects invalid barcode, locked initial status, duplicate barcode, and missing book")
    void registerCopyRejections() {
        assertThatThrownBy(() -> service.registerCopy("9780132350884", "LMS-COPY-9001", BookCopyStatus.LOANED))
                .isInstanceOf(IllegalCopyTransitionException.class);
        assertThatThrownBy(() -> service.registerCopy("9780132350884", "BAD-12"))
                .isInstanceOf(InvalidBarcodeException.class);

        when(bookCopyRepository.existsByBarcode("LMS-COPY-9002")).thenReturn(true);
        assertThatThrownBy(() -> service.registerCopy("9780132350884", "LMS-COPY-9002"))
                .isInstanceOf(DuplicateBarcodeException.class);

        when(bookCopyRepository.existsByBarcode("LMS-COPY-9003")).thenReturn(false);
        when(bookRepository.findByIsbn13("9780000000000")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.registerCopy("9780000000000", "LMS-COPY-9003"))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    @DisplayName("changeStatusManually blocks LOANED/RESERVED and closed LOST loans while allowing valid manual transitions")
    void changeStatusManuallyGuards() {
        Book b = book();
        BookCopy loaned = new BookCopy("LMS-COPY-9010", b, BookCopyStatus.LOANED);
        when(bookCopyRepository.findByBarcode("LMS-COPY-9010")).thenReturn(Optional.of(loaned));
        assertThatThrownBy(() -> service.changeStatusManually("9780132350884", "LMS-COPY-9010", BookCopyStatus.AVAILABLE))
                .isInstanceOf(IllegalCopyTransitionException.class);

        BookCopy lost = new BookCopy("LMS-COPY-9011", b, BookCopyStatus.LOST);
        when(bookCopyRepository.findByBarcode("LMS-COPY-9011")).thenReturn(Optional.of(lost));
        when(loanRepository.existsByBookCopyBarcodeAndStatus("LMS-COPY-9011", LoanStatus.LOST)).thenReturn(true);
        assertThatThrownBy(() -> service.changeStatusManually("9780132350884", "LMS-COPY-9011", BookCopyStatus.AVAILABLE))
                .isInstanceOf(IllegalCopyTransitionException.class);

        BookCopy avail = new BookCopy("LMS-COPY-9012", b, BookCopyStatus.AVAILABLE);
        when(bookCopyRepository.findByBarcode("LMS-COPY-9012")).thenReturn(Optional.of(avail));
        when(bookCopyRepository.saveAndFlush(avail)).thenReturn(avail);
        assertThat(service.changeStatusManually("9780132350884", "LMS-COPY-9012", BookCopyStatus.MAINTENANCE).getStatus())
                .isEqualTo(BookCopyStatus.MAINTENANCE);

        assertThatThrownBy(() -> service.changeStatusManually("9999999999999", "LMS-COPY-9012", BookCopyStatus.AVAILABLE))
                .isInstanceOf(CopyNotFoundException.class);
    }

    @Test
    @DisplayName("allowedManualTargets excludes LOANED and RESERVED and empties for closed LOST loan")
    void allowedManualTargetsMatrix() {
        assertThat(service.allowedManualTargets(BookCopyStatus.LOANED)).isEmpty();
        assertThat(service.allowedManualTargets(BookCopyStatus.RESERVED)).isEmpty();
        assertThat(service.allowedManualTargets(BookCopyStatus.AVAILABLE))
                .containsExactlyInAnyOrder(BookCopyStatus.MAINTENANCE, BookCopyStatus.LOST);
        when(loanRepository.existsByBookCopyBarcodeAndStatus("LMS-COPY-9011", LoanStatus.LOST)).thenReturn(true);
        assertThat(service.allowedManualTargetsForCopy("LMS-COPY-9011", BookCopyStatus.LOST)).isEmpty();
    }
}
