/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Thrown when a memberId violates the synthetic ID pattern or memberType prefix rule (LMS-006).
 */
package edu.adu.lms.admin;

public class InvalidMemberIdException extends RuntimeException {

    public InvalidMemberIdException(String message) {
        super(message);
    }
}
