/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Domain exception thrown when a loan renewal violates BR-004, BR-005, or BR-011 (LMS-014).
 */
package edu.adu.lms.circulation;

public class LoanRenewalRejectedException extends RuntimeException {

    private final String code;

    public LoanRenewalRejectedException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
