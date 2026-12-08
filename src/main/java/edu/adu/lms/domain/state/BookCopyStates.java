/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Registry mapping BookCopyStatus enums to stateless GoF BookCopyState singletons (LMS-005).
 */
package edu.adu.lms.domain.state;

import edu.adu.lms.domain.enums.BookCopyStatus;

public final class BookCopyStates {

    private BookCopyStates() {
    }

    public static BookCopyState of(BookCopyStatus status) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
