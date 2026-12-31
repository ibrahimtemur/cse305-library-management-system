/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Domain exception raised when a reservation placement or cancellation violates BR-011..BR-014 (LMS-017 / LMS-012).
 */
package edu.adu.lms.circulation;

public class ReservationRejectedException extends RuntimeException {

    private final String code;

    public ReservationRejectedException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
