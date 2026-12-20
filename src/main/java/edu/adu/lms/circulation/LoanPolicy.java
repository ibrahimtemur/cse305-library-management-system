/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Borrowing quota and standard duration policy constants (BR-002, BR-003, BR-006).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.enums.MemberType;

public final class LoanPolicy {

    public static final int STANDARD_LOAN_DAYS = 30;
    public static final int COOLDOWN_DAYS = 30;

    private LoanPolicy() {
    }

    public static int maxLoansFor(MemberType memberType) {
        if (memberType == null) {
            throw new IllegalArgumentException("MemberType must not be null.");
        }
        return switch (memberType) {
            case ACADEMIC_STAFF -> 7;
            case STUDENT, ADMINISTRATIVE_STAFF -> 3;
        };
    }
}
