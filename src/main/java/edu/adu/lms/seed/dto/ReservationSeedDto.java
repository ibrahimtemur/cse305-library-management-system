/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Seed JSON DTO mapping a record in data/seed/reservations.json.
 */
package edu.adu.lms.seed.dto;

import edu.adu.lms.domain.enums.ReservationStatus;

import java.time.LocalDate;

/**
 * Immutable JSON projection for {@code reservations.json}.
 */
public record ReservationSeedDto(
        String reservationId,
        String isbn13,
        String memberId,
        Integer queuePosition,
        ReservationStatus status,
        LocalDate createdOn,
        String readyCopyBarcode,
        LocalDate readyOn,
        LocalDate holdUntil
) {
}
