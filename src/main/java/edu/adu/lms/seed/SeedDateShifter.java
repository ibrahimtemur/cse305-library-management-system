/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Shifts Seed v2 dates relative to REFERENCE_DATE (2026-10-22) using an injected Clock.
 */
package edu.adu.lms.seed;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Computes the day offset between {@link #REFERENCE_DATE} and runtime date and shifts seed dates consistently.
 */
@Component
public class SeedDateShifter {

    public static final LocalDate REFERENCE_DATE = LocalDate.of(2026, 10, 22);

    private final Clock clock;

    public SeedDateShifter(Clock clock) {
        this.clock = clock;
    }

    public long computeDeltaDays() {
        throw new UnsupportedOperationException("Not yet implemented (TDD Red)");
    }

    public LocalDate shift(LocalDate date) {
        throw new UnsupportedOperationException("Not yet implemented (TDD Red)");
    }

    public LocalDate shift(LocalDate date, long deltaDays) {
        throw new UnsupportedOperationException("Not yet implemented (TDD Red)");
    }
}
