/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Thrown when attempting an invalid MemberStatus transition such as suspending a suspended member (LMS-006).
 */
package edu.adu.lms.admin;

public class IllegalMemberStatusException extends RuntimeException {

    public IllegalMemberStatusException(String message) {
        super(message);
    }
}
