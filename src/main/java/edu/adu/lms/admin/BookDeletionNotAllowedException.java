/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Exception thrown when deleting a book is blocked due to existing copies, loans, or reservations (LMS-005).
 */
package edu.adu.lms.admin;

public class BookDeletionNotAllowedException extends RuntimeException {

    public BookDeletionNotAllowedException(String message) {
        super(message);
    }
}
