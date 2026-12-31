/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Result DTO returned after paying or waiving a fine on a closed loan (LMS-011).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.enums.FineStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FineSettlementResult(
        String fineId,
        String loanId,
        String memberId,
        BigDecimal amount,
        String currency,
        FineStatus newStatus,
        LocalDate settledOn,
        String settledByUsername,
        long remainingUnpaidFineCount,
        boolean memberUnblocked
) {
}
