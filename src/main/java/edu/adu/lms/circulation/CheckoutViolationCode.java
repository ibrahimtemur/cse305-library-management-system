/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Enumerates all checkout eligibility violation codes for LMS-007.
 */
package edu.adu.lms.circulation;

public enum CheckoutViolationCode {
    MEMBER_NOT_FOUND,
    MEMBER_SUSPENDED,
    OVERDUE_LOAN,
    UNPAID_FINE,
    QUOTA_EXCEEDED,
    COPY_NOT_FOUND,
    REFERENCE_ONLY,
    COPY_NOT_AVAILABLE,
    ACTIVE_LOAN_EXISTS,
    COOLDOWN_ACTIVE
}
