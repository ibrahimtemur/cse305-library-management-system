/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Domain exception raised when checkout eligibility checks fail with one or more violations (LMS-007).
 */
package edu.adu.lms.circulation;

import java.util.List;
import java.util.stream.Collectors;

public class CheckoutRejectedException extends RuntimeException {

    private final List<CheckoutViolation> violations;

    public CheckoutRejectedException(List<CheckoutViolation> violations) {
        super(formatMessage(violations));
        this.violations = violations == null ? List.of() : List.copyOf(violations);
    }

    public List<CheckoutViolation> getViolations() {
        return violations;
    }

    private static String formatMessage(List<CheckoutViolation> violations) {
        if (violations == null || violations.isEmpty()) {
            return "Checkout rejected.";
        }
        return violations.stream()
                .map(CheckoutViolation::message)
                .collect(Collectors.joining(" "));
    }
}
