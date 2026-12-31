/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Title-level reservation status enumeration extended with terminal states (DEC-31 / LMS-017 / LMS-012).
 */
package edu.adu.lms.domain.enums;

public enum ReservationStatus {
    WAITING,
    READY,
    FULFILLED,
    CANCELLED,
    EXPIRED;

    public boolean isOpen() {
        return this == WAITING || this == READY;
    }
}
