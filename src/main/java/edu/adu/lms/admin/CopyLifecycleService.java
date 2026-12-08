/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Application service for physical copy registration and GoF State lifecycle transitions (LMS-005).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class CopyLifecycleService {

    public static final Set<BookCopyStatus> MANUAL_INITIAL_STATUSES =
            EnumSet.of(BookCopyStatus.AVAILABLE, BookCopyStatus.MAINTENANCE);

    public static final Set<BookCopyStatus> MANUAL_LOCKED_STATUSES =
            EnumSet.of(BookCopyStatus.LOANED, BookCopyStatus.RESERVED);

    public BookCopy registerCopy(String isbn13, String barcode) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public BookCopy registerCopy(String isbn13, String barcode, BookCopyStatus initialStatus) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public BookCopy changeStatus(String barcode, BookCopyStatus targetStatus) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public BookCopy changeStatusManually(String isbn13, String barcode, BookCopyStatus targetStatus) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public Set<BookCopyStatus> allowedManualTargets(BookCopyStatus currentStatus) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public List<BookCopy> listCopiesForBook(String isbn13) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public long countCopiesForBook(String isbn13) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
