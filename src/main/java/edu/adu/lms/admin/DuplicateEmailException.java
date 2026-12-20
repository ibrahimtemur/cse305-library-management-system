/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Thrown when registering or updating a member with a duplicate email address (LMS-006).
 */
package edu.adu.lms.admin;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A member with email '" + email + "' already exists.");
    }
}
