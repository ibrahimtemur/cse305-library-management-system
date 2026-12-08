/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Exception thrown when a copy barcode fails LMS-COPY-* format validation (LMS-005).
 */
package edu.adu.lms.admin;

public class InvalidBarcodeException extends RuntimeException {

    public InvalidBarcodeException(String message) {
        super(message);
    }
}
