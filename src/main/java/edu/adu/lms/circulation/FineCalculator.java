/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure deterministic overdue-day and uncapped daily fine calculator (BR-007, BR-008, BR-009, BR-015, LMS-009).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Loan;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class FineCalculator {

    public static final BigDecimal DAILY_FINE_RATE = new BigDecimal("0.25");
    public static final String CURRENCY = "TRY";

    private FineCalculator() {
    }

    public static LocalDate effectiveEndDate(Loan loan, LocalDate referenceDate) {
        Objects.requireNonNull(loan, "Loan must not be null.");
        Objects.requireNonNull(referenceDate, "Reference date must not be null.");
        if (loan.getLostReportedOn() != null) {
            return loan.getLostReportedOn();
        }
        if (loan.getReturnDate() != null) {
            return loan.getReturnDate();
        }
        return referenceDate;
    }

    public static int overdueDays(LocalDate dueDate, LocalDate endDate) {
        Objects.requireNonNull(dueDate, "Due date must not be null.");
        Objects.requireNonNull(endDate, "End date must not be null.");
        long diff = ChronoUnit.DAYS.between(dueDate, endDate);
        return diff <= 0 ? 0 : Math.toIntExact(diff);
    }

    public static BigDecimal calculateAmount(int overdueDays) {
        if (overdueDays < 0) {
            throw new IllegalArgumentException("Overdue days must not be negative: " + overdueDays);
        }
        return DAILY_FINE_RATE
                .multiply(BigDecimal.valueOf(overdueDays))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public static FineAssessment assess(Loan loan, LocalDate referenceDate) {
        Objects.requireNonNull(loan, "Loan must not be null.");
        LocalDate endDate = effectiveEndDate(loan, referenceDate);
        int days = overdueDays(loan.getDueDate(), endDate);
        BigDecimal amount = calculateAmount(days);
        return new FineAssessment(endDate, days, amount, CURRENCY, days > 0);
    }
}
