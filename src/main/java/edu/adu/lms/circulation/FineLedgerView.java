/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Immutable aggregate DTO for the /desk/fines overdue and fine ledger view (LMS-009).
 */
package edu.adu.lms.circulation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FineLedgerView(
        LocalDate asOfDate,
        String activeFilter,
        long activeOverdueCount,
        long unpaidFineCount,
        long paidFineCount,
        long waivedFineCount,
        long allFineCount,
        BigDecimal totalUnpaidAmount,
        long pendingSyncCount,
        List<OverdueLoanView> activeOverdueLoans,
        List<FineLedgerRow> fines,
        BigDecimal persistedUnpaidAmount,
        BigDecimal pendingSyncDelta
) {
}
