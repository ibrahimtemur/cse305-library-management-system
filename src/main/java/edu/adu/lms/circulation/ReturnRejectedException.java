/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Domain exception thrown when a desk return request fails validation or state rules (LMS-010).
 */
package edu.adu.lms.circulation;

public class ReturnRejectedException extends RuntimeException {

    private final ReturnRejectionCode code;

    public ReturnRejectedException(ReturnRejectionCode code, String message) {
        super(message);
        this.code = code;
    }

    public ReturnRejectionCode getCode() {
        return code;
    }
}
