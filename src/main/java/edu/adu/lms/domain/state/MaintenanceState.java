/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Concrete GoF State representing a MAINTENANCE physical book copy (LMS-005).
 */
package edu.adu.lms.domain.state;

import edu.adu.lms.domain.enums.BookCopyStatus;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public final class MaintenanceState implements BookCopyState {

    private static final Set<BookCopyStatus> ALLOWED = Collections.unmodifiableSet(EnumSet.of(
            BookCopyStatus.AVAILABLE,
            BookCopyStatus.LOST
    ));

    @Override
    public BookCopyStatus status() {
        return BookCopyStatus.MAINTENANCE;
    }

    @Override
    public Set<BookCopyStatus> allowedTargets() {
        return ALLOWED;
    }
}
