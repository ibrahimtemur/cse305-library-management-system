/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Shifts Seed v2 dates relative to REFERENCE_DATE (2026-10-22) using an injected Clock.
 */
package edu.adu.lms.seed;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Computes the day offset between {@link #REFERENCE_DATE} and runtime date and shifts seed dates consistently.
 */
@Component
public class SeedDateShifter {

    public static final LocalDate REFERENCE_DATE = LocalDate.of(2026, 10, 22);

    private final Clock clock;

    public SeedDateShifter(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Returns {@code LocalDate.now(clock) - REFERENCE_DATE} in calendar days.
     */
    public long computeDeltaDays() {
        return ChronoUnit.DAYS.between(REFERENCE_DATE, LocalDate.now(clock));
    }

    /**
     * Shifts the given date using the current {@link #computeDeltaDays()} offset, preserving {@code null}.
     */
    public LocalDate shift(LocalDate date) {
        return shift(date, computeDeltaDays());
    }

    /**
     * Shifts the given date by an explicit {@code deltaDays} offset, preserving {@code null}.
     */
    public LocalDate shift(LocalDate date, long deltaDays) {
        return date == null ? null : date.plusDays(deltaDays);
    }
}
