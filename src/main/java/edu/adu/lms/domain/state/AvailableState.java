/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Concrete GoF State representing an AVAILABLE physical book copy (LMS-005).
 */
package edu.adu.lms.domain.state;

import edu.adu.lms.domain.enums.BookCopyStatus;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public final class AvailableState implements BookCopyState {

    private static final Set<BookCopyStatus> ALLOWED = Collections.unmodifiableSet(EnumSet.of(
            BookCopyStatus.LOANED,
            BookCopyStatus.RESERVED,
            BookCopyStatus.MAINTENANCE,
            BookCopyStatus.LOST
    ));

    @Override
    public BookCopyStatus status() {
        return BookCopyStatus.AVAILABLE;
    }

    @Override
    public Set<BookCopyStatus> allowedTargets() {
        return ALLOWED;
    }
}
