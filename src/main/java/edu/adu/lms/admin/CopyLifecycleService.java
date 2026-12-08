/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Application service for physical copy registration and GoF State lifecycle transitions (LMS-005).
 */
package edu.adu.lms.admin;

import edu.adu.lms.catalog.BookNotFoundException;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.state.BookCopyStates;
import edu.adu.lms.domain.state.IllegalCopyTransitionException;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class CopyLifecycleService {

    public static final Set<BookCopyStatus> MANUAL_INITIAL_STATUSES =
            Collections.unmodifiableSet(EnumSet.of(BookCopyStatus.AVAILABLE, BookCopyStatus.MAINTENANCE));

    public static final Set<BookCopyStatus> MANUAL_LOCKED_STATUSES =
            Collections.unmodifiableSet(EnumSet.of(BookCopyStatus.LOANED, BookCopyStatus.RESERVED));

    private static final Pattern BARCODE_PATTERN = Pattern.compile("^LMS-COPY-\\d{4,8}$");

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;

    public CopyLifecycleService(BookRepository bookRepository, BookCopyRepository bookCopyRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    @Transactional
    public BookCopy registerCopy(String isbn13, String barcode) {
        return registerCopy(isbn13, barcode, BookCopyStatus.AVAILABLE);
    }

    @Transactional
    public BookCopy registerCopy(String isbn13, String barcode, BookCopyStatus initialStatus) {
        BookCopyStatus effectiveStatus = initialStatus == null ? BookCopyStatus.AVAILABLE : initialStatus;
        if (!MANUAL_INITIAL_STATUSES.contains(effectiveStatus)) {
            throw new IllegalCopyTransitionException(
                    "New copies can only be registered as AVAILABLE or MAINTENANCE, not " + effectiveStatus);
        }

        String normalizedBarcode = validateAndNormalizeBarcode(barcode);
        if (bookCopyRepository.existsByBarcode(normalizedBarcode)) {
            throw new DuplicateBarcodeException(normalizedBarcode);
        }

        String trimmedIsbn = isbn13 == null ? "" : isbn13.trim();
        Book book = bookRepository.findByIsbn13(trimmedIsbn)
                .orElseThrow(() -> new BookNotFoundException(trimmedIsbn));

        BookCopy copy = new BookCopy(normalizedBarcode, book, effectiveStatus);
        return bookCopyRepository.saveAndFlush(copy);
    }

    @Transactional
    public BookCopy changeStatus(String barcode, BookCopyStatus targetStatus) {
        BookCopy copy = findByBarcodeOrThrow(barcode);
        copy.transitionTo(targetStatus);
        return bookCopyRepository.saveAndFlush(copy);
    }

    @Transactional
    public BookCopy changeStatusManually(String isbn13, String barcode, BookCopyStatus targetStatus) {
        BookCopy copy = findByBarcodeOrThrow(barcode);
        String trimmedIsbn = isbn13 == null ? "" : isbn13.trim();
        if (!copy.getBook().getIsbn13().equals(trimmedIsbn)) {
            throw new CopyNotFoundException(barcode);
        }
        if (MANUAL_LOCKED_STATUSES.contains(copy.getStatus())) {
            throw new IllegalCopyTransitionException(
                    "Copy " + copy.getBarcode() + " is " + copy.getStatus()
                            + " and cannot be changed manually; use circulation desk workflows.");
        }
        if (targetStatus == null || MANUAL_LOCKED_STATUSES.contains(targetStatus)) {
            throw new IllegalCopyTransitionException(
                    "Manual transition of copy " + copy.getBarcode() + " to " + targetStatus
                            + " is not permitted; use circulation desk workflows.");
        }
        copy.transitionTo(targetStatus);
        return bookCopyRepository.saveAndFlush(copy);
    }

    public Set<BookCopyStatus> allowedManualTargets(BookCopyStatus currentStatus) {
        if (currentStatus == null || MANUAL_LOCKED_STATUSES.contains(currentStatus)) {
            return Set.of();
        }
        EnumSet<BookCopyStatus> manual = EnumSet.noneOf(BookCopyStatus.class);
        for (BookCopyStatus candidate : BookCopyStates.of(currentStatus).allowedTargets()) {
            if (!MANUAL_LOCKED_STATUSES.contains(candidate)) {
                manual.add(candidate);
            }
        }
        return Collections.unmodifiableSet(manual);
    }

    @Transactional(readOnly = true)
    public List<BookCopy> listCopiesForBook(String isbn13) {
        return bookCopyRepository.findByBookIsbn13OrderByBarcodeAsc(isbn13);
    }

    @Transactional(readOnly = true)
    public long countCopiesForBook(String isbn13) {
        return bookCopyRepository.countByBookIsbn13(isbn13);
    }

    private BookCopy findByBarcodeOrThrow(String rawBarcode) {
        String normalized = rawBarcode == null ? "" : rawBarcode.trim().toUpperCase(Locale.ROOT);
        return bookCopyRepository.findByBarcode(normalized)
                .orElseThrow(() -> new CopyNotFoundException(normalized));
    }

    private static String validateAndNormalizeBarcode(String rawBarcode) {
        if (rawBarcode == null || rawBarcode.isBlank()) {
            throw new InvalidBarcodeException("Copy barcode is required (expected LMS-COPY-XXXX).");
        }
        String normalized = rawBarcode.trim().toUpperCase(Locale.ROOT);
        if (!BARCODE_PATTERN.matcher(normalized).matches()) {
            throw new InvalidBarcodeException(
                    "Invalid barcode '" + normalized + "': must match LMS-COPY-XXXX (4 to 8 digits).");
        }
        return normalized;
    }
}
