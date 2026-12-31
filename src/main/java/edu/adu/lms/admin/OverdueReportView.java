/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Read-model DTO for the actionable overdue active loans and unpaid fines report at /admin/reports/overdue (LMS-021, ACT-S3-02).
 */
package edu.adu.lms.admin;

import edu.adu.lms.circulation.FineLedgerRow;
import edu.adu.lms.circulation.FineSummaryDto;
import edu.adu.lms.circulation.OverdueLoanView;

import java.time.LocalDate;
import java.util.List;

public record OverdueReportView(
        LocalDate asOfDate,
        FineSummaryDto fineSummary,
        List<OverdueLoanView> overdueLoans,
        List<FineLedgerRow> unpaidFines
) {
}
