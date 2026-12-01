/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure unit tests for SeedDateShifter covering delta calculation, null handling, and calendar boundaries.
 */
package edu.adu.lms.seed;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class SeedDateShifterTest {

    private static Clock utcClockOn(LocalDate date) {
        Instant instant = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        return Clock.fixed(instant, ZoneOffset.UTC);
    }

    @Test
    @DisplayName("Computes positive delta when runtime date is after REFERENCE_DATE")
    void computesPositiveDelta() {
        SeedDateShifter shifter = new SeedDateShifter(utcClockOn(LocalDate.of(2026, 12, 1)));

        assertThat(shifter.computeDeltaDays()).isEqualTo(40L);
        assertThat(shifter.shift(LocalDate.of(2026, 10, 22))).isEqualTo(LocalDate.of(2026, 12, 1));
    }

    @Test
    @DisplayName("Computes zero delta on REFERENCE_DATE")
    void computesZeroDelta() {
        SeedDateShifter shifter = new SeedDateShifter(utcClockOn(SeedDateShifter.REFERENCE_DATE));

        assertThat(shifter.computeDeltaDays()).isZero();
        assertThat(shifter.shift(LocalDate.of(2026, 10, 1))).isEqualTo(LocalDate.of(2026, 10, 1));
    }

    @Test
    @DisplayName("Computes negative delta when runtime date is before REFERENCE_DATE")
    void computesNegativeDelta() {
        SeedDateShifter shifter = new SeedDateShifter(utcClockOn(LocalDate.of(2026, 10, 12)));

        assertThat(shifter.computeDeltaDays()).isEqualTo(-10L);
        assertThat(shifter.shift(LocalDate.of(2026, 10, 22))).isEqualTo(LocalDate.of(2026, 10, 12));
    }

    @Test
    @DisplayName("Preserves null dates as null regardless of delta")
    void preservesNullDates() {
        SeedDateShifter shifter = new SeedDateShifter(utcClockOn(LocalDate.of(2026, 12, 1)));

        assertThat(shifter.shift(null)).isNull();
        assertThat(shifter.shift(null, 40L)).isNull();
    }

    @Test
    @DisplayName("Handles month, year, and leap-year boundaries accurately")
    void handlesCalendarBoundaries() {
        // 2026-10-22 -> 2028-02-29 is 495 days (2028 is a leap year)
        SeedDateShifter shifter = new SeedDateShifter(utcClockOn(LocalDate.of(2028, 2, 29)));

        assertThat(shifter.computeDeltaDays()).isEqualTo(495L);
        assertThat(shifter.shift(LocalDate.of(2026, 10, 22))).isEqualTo(LocalDate.of(2028, 2, 29));
        assertThat(shifter.shift(LocalDate.of(2026, 12, 20), 15L)).isEqualTo(LocalDate.of(2027, 1, 4));
    }
}
