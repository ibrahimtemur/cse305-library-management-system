/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Immutable KPI snapshot DTO for the librarian operational dashboard at /admin/dashboard (LMS-015, ACT-S3-02).
 */
package edu.adu.lms.admin;

import edu.adu.lms.circulation.FineSummaryDto;

import java.time.LocalDate;

public record DashboardKpiView(
        LocalDate asOfDate,
        long totalBooks,
        long circulatingBooks,
        long referenceOnlyBooks,
        long totalCopies,
        long availableCopies,
        long loanedCopies,
        long maintenanceCopies,
        long lostCopies,
        long reservedCopies,
        long totalMembers,
        long activeMembers,
        long suspendedMembers,
        long activeLoans,
        long overdueActiveLoans,
        long dueSoonLoans,
        long onTimeLoans,
        FineSummaryDto fineSummary,
        long openReservations,
        long readyHolds,
        long waitingReservations
) {
}
