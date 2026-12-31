/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Domain exception thrown when fine payment or waiver violates BR-010 or lifecycle rules (LMS-011).
 */
package edu.adu.lms.circulation;

public class FineSettlementRejectedException extends RuntimeException {

    private final String code;

    public FineSettlementRejectedException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
