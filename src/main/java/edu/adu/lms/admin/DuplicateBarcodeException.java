/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Exception thrown when registering a physical copy with an existing barcode (LMS-005).
 */
package edu.adu.lms.admin;

public class DuplicateBarcodeException extends RuntimeException {

    public DuplicateBarcodeException(String barcode) {
        super("A physical copy with barcode " + barcode + " already exists.");
    }
}
