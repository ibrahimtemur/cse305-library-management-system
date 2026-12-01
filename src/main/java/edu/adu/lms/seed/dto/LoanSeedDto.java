/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Seed JSON DTO mapping a record in data/seed/loans.json.
 */
package edu.adu.lms.seed.dto;

import edu.adu.lms.domain.enums.LoanStatus;

import java.time.LocalDate;

/**
 * Immutable JSON projection for {@code loans.json}.
 */
public record LoanSeedDto(
        String loanId,
        String memberId,
        String copyBarcode,
        LocalDate checkoutDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LocalDate lostReportedOn,
        LoanStatus status,
        Integer renewalCount,
        LocalDate renewedOn
) {
}
