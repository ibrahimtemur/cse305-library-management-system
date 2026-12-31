/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Shared single-source fine KPI summary DTO separating persisted UNPAID totals from live accrual delta (ACT-S3-02).
 */
package edu.adu.lms.circulation;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FineSummaryDto(
        LocalDate asOfDate,
        long activeOverdueCount,
        long unpaidFineCount,
        long paidFineCount,
        long waivedFineCount,
        long allFineCount,
        BigDecimal persistedUnpaidAmount,
        BigDecimal pendingSyncDelta,
        BigDecimal totalLiveUnpaidAmount,
        long pendingSyncCount
) {
}
