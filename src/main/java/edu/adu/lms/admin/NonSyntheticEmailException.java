/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Thrown when a member email does not use the synthetic @synthetic.lms.local domain (BR-018, LMS-006).
 */
package edu.adu.lms.admin;

public class NonSyntheticEmailException extends RuntimeException {

    public NonSyntheticEmailException(String message) {
        super(message);
    }
}
