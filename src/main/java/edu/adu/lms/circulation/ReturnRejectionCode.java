/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Machine-readable rejection reason codes for desk return validation (LMS-010).
 */
package edu.adu.lms.circulation;

public enum ReturnRejectionCode {
    INVALID_BARCODE,
    COPY_NOT_FOUND,
    COPY_NOT_LOANED,
    NO_ACTIVE_LOAN
}
