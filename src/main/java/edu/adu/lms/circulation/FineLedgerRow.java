/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Immutable ledger row DTO combining persisted fine metadata with live accrual drift flag (LMS-009).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FineLedgerRow(
        String fineId,
        String loanId,
        LoanStatus loanStatus,
        String memberId,
        String memberFullName,
        MemberType memberType,
        MemberStatus memberStatus,
        String bookTitle,
        String bookAuthors,
        String copyBarcode,
        LocalDate dueDate,
        int overdueDays,
        BigDecimal amount,
        String currency,
        FineStatus status,
        LocalDate assessedOn,
        LocalDate settledOn,
        String settledByUsername,
        boolean liveAccrualDrift
) {
}
