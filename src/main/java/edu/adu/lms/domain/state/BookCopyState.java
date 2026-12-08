/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: GoF State interface defining legal lifecycle transitions for a BookCopy (LMS-005).
 */
package edu.adu.lms.domain.state;

import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;

import java.util.Set;

public interface BookCopyState {

    BookCopyStatus status();

    Set<BookCopyStatus> allowedTargets();

    default boolean canTransitionTo(BookCopyStatus target) {
        return target != null && allowedTargets().contains(target);
    }

    default BookCopyStatus transition(BookCopy copy, BookCopyStatus target) {
        String barcode = copy != null && copy.getBarcode() != null ? copy.getBarcode() : "<unknown>";
        if (!canTransitionTo(target)) {
            throw new IllegalCopyTransitionException(barcode, status(), target);
        }
        return target;
    }
}
