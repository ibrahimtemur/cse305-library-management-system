/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Immutable assessment result produced by FineCalculator for a loan (LMS-009).
 */
package edu.adu.lms.circulation;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FineAssessment(
        LocalDate effectiveEndDate,
        int overdueDays,
        BigDecimal amount,
        String currency,
        boolean overdue
) {
}
