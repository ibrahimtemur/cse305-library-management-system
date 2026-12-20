/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Thrown when registering a member with an already existing memberId (LMS-006).
 */
package edu.adu.lms.admin;

public class DuplicateMemberIdException extends RuntimeException {

    public DuplicateMemberIdException(String memberId) {
        super("A member with ID '" + memberId + "' already exists.");
    }
}
