/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Exception thrown when creating a book with an ISBN-13 that already exists (LMS-005).
 */
package edu.adu.lms.admin;

public class DuplicateIsbnException extends RuntimeException {

    public DuplicateIsbnException(String isbn13) {
        super("A book with ISBN-13 " + isbn13 + " already exists.");
    }
}
