/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Immutable value object describing a single checkout eligibility violation (LMS-007).
 */
package edu.adu.lms.circulation;

public record CheckoutViolation(CheckoutViolationCode code, String message) {
}
