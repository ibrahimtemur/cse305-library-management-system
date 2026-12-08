/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Concrete GoF State representing a LOANED physical book copy (LMS-005).
 */
package edu.adu.lms.domain.state;

import edu.adu.lms.domain.enums.BookCopyStatus;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public final class LoanedState implements BookCopyState {

    private static final Set<BookCopyStatus> ALLOWED = Collections.unmodifiableSet(EnumSet.of(
            BookCopyStatus.AVAILABLE,
            BookCopyStatus.RESERVED,
            BookCopyStatus.LOST
    ));

    @Override
    public BookCopyStatus status() {
        return BookCopyStatus.LOANED;
    }

    @Override
    public Set<BookCopyStatus> allowedTargets() {
        return ALLOWED;
    }
}
