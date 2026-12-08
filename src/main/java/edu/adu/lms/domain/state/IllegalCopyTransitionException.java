/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Domain exception thrown when an illegal BookCopy state transition is requested (LMS-005).
 */
package edu.adu.lms.domain.state;

import edu.adu.lms.domain.enums.BookCopyStatus;

public class IllegalCopyTransitionException extends RuntimeException {

    public IllegalCopyTransitionException(String barcode, BookCopyStatus from, BookCopyStatus to) {
        super("Cannot change copy " + barcode + " from " + from + " to " + to);
    }

    public IllegalCopyTransitionException(String message) {
        super(message);
    }
}
