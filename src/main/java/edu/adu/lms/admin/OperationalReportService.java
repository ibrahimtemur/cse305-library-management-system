/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Read-only service building the actionable overdue loans (sorted DESC by overdueDays) and unpaid fines report (LMS-021, ACT-S3-02).
 */
package edu.adu.lms.admin;

import edu.adu.lms.circulation.FineLedgerView;
import edu.adu.lms.circulation.FineSummaryDto;
import edu.adu.lms.circulation.FineSummaryService;
import edu.adu.lms.circulation.OverdueFineService;
import edu.adu.lms.circulation.OverdueLoanView;
import edu.adu.lms.domain.enums.FineStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OperationalReportService {

    private final OverdueFineService overdueFineService;
    private final FineSummaryService fineSummaryService;

    public OperationalReportService(
            OverdueFineService overdueFineService,
            FineSummaryService fineSummaryService
    ) {
        this.overdueFineService = overdueFineService;
        this.fineSummaryService = fineSummaryService;
    }

    public OverdueReportView buildOverdueReport() {
        // Single-snapshot read from one FineLedgerView prevents header/row divergence (REV-S3-009).
        FineLedgerView unpaidLedger = overdueFineService.ledger(FineStatus.UNPAID);
        FineSummaryDto summary = new FineSummaryDto(
                unpaidLedger.asOfDate(),
                unpaidLedger.activeOverdueCount(),
                unpaidLedger.unpaidFineCount(),
                unpaidLedger.paidFineCount(),
                unpaidLedger.waivedFineCount(),
                unpaidLedger.allFineCount(),
                unpaidLedger.persistedUnpaidAmount(),
                unpaidLedger.pendingSyncDelta(),
                unpaidLedger.totalUnpaidAmount(),
                unpaidLedger.pendingSyncCount()
        );
        List<OverdueLoanView> sortedOverdue = unpaidLedger.activeOverdueLoans().stream()
                .sorted(Comparator
                        .comparingInt(OverdueLoanView::overdueDays).reversed()
                        .thenComparing(OverdueLoanView::dueDate)
                        .thenComparing(OverdueLoanView::loanId))
                .toList();

        return new OverdueReportView(
                summary.asOfDate(),
                summary,
                sortedOverdue,
                unpaidLedger.fines()
        );
    }
}
