/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Concrete GoF State representing an AVAILABLE physical book copy (LMS-005).
 */
package edu.adu.lms.domain.state;

import edu.adu.lms.domain.enums.BookCopyStatus;

import java.util.Set;

public final class AvailableState implements BookCopyState {

    @Override
    public BookCopyStatus status() {
        return BookCopyStatus.AVAILABLE;
    }

    @Override
    public Set<BookCopyStatus> allowedTargets() {
        throw new UnsupportedOperationException("Not implemented");
    }
}
