/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Seed JSON DTO mapping a record in data/seed/fines.json.
 */
package edu.adu.lms.seed.dto;

import edu.adu.lms.domain.enums.FineStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Immutable JSON projection for {@code fines.json}.
 */
public record FineSeedDto(
        String fineId,
        String loanId,
        String memberId,
        Integer overdueDays,
        BigDecimal amount,
        String currency,
        FineStatus status,
        LocalDate assessedOn,
        LocalDate settledOn,
        String settledBy
) {
}
