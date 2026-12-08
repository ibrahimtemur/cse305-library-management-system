/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Registry mapping BookCopyStatus enums to stateless GoF BookCopyState singletons (LMS-005).
 */
package edu.adu.lms.domain.state;

import edu.adu.lms.domain.enums.BookCopyStatus;

import java.util.EnumMap;
import java.util.Map;

public final class BookCopyStates {

    private static final Map<BookCopyStatus, BookCopyState> REGISTRY = new EnumMap<>(BookCopyStatus.class);

    static {
        REGISTRY.put(BookCopyStatus.AVAILABLE, new AvailableState());
        REGISTRY.put(BookCopyStatus.LOANED, new LoanedState());
        REGISTRY.put(BookCopyStatus.RESERVED, new ReservedState());
        REGISTRY.put(BookCopyStatus.MAINTENANCE, new MaintenanceState());
        REGISTRY.put(BookCopyStatus.LOST, new LostState());
    }

    private BookCopyStates() {
    }

    public static BookCopyState of(BookCopyStatus status) {
        if (status == null) {
            throw new IllegalCopyTransitionException("BookCopy status cannot be null.");
        }
        BookCopyState state = REGISTRY.get(status);
        if (state == null) {
            throw new IllegalCopyTransitionException("Unsupported copy status: " + status);
        }
        return state;
    }
}
