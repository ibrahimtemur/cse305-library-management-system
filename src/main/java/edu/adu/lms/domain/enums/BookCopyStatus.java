/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Physical copy lifecycle state enumeration enforcing BR-017 in the HW01 domain model.
 */
package edu.adu.lms.domain.enums;

public enum BookCopyStatus {
    AVAILABLE,
    LOANED,
    RESERVED,
    MAINTENANCE,
    LOST
}
