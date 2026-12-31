/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for OperationalReportService sorting and KPI consistency (LMS-021).
 */
package edu.adu.lms.unit;

import edu.adu.lms.admin.OperationalReportService;
import edu.adu.lms.admin.OverdueReportView;
import edu.adu.lms.circulation.FineLedgerView;
import edu.adu.lms.circulation.FineSummaryDto;
import edu.adu.lms.circulation.FineSummaryService;
import edu.adu.lms.circulation.OverdueFineService;
import edu.adu.lms.circulation.OverdueLoanView;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OperationalReportServiceUnitTest {

    @Mock private OverdueFineService overdueFineService;
    @Mock private FineSummaryService fineSummaryService;

    @InjectMocks private OperationalReportService service;

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Test
    @DisplayName("buildOverdueReport sorts active overdue loans descending by overdueDays and tie-breaks by loanId")
    void sortsOverdueDesc() {
        OverdueLoanView v1 = new OverdueLoanView("LOAN-0002", "M1", "A B", MemberType.STUDENT, MemberStatus.ACTIVE, "T1", "Au", "BC1", TODAY.minusDays(5), 5, new BigDecimal("1.25"), "TRY", null, null, true);
        OverdueLoanView v2 = new OverdueLoanView("LOAN-0001", "M2", "C D", MemberType.STUDENT, MemberStatus.ACTIVE, "T2", "Au", "BC2", TODAY.minusDays(20), 20, new BigDecimal("5.00"), "TRY", null, null, true);
        OverdueLoanView v3 = new OverdueLoanView("LOAN-0003", "M3", "E F", MemberType.STUDENT, MemberStatus.ACTIVE, "T3", "Au", "BC3", TODAY.minusDays(20), 20, new BigDecimal("5.00"), "TRY", null, null, true);

        FineSummaryDto summary = new FineSummaryDto(TODAY, 3, 1, 0, 0, 1, new BigDecimal("1.25"), new BigDecimal("10.00"), new BigDecimal("11.25"), 2);
        FineLedgerView ledger = new FineLedgerView(TODAY, "UNPAID", 3, 1, 0, 0, 1, new BigDecimal("11.25"), 2, List.of(v1, v3, v2), List.of(), new BigDecimal("1.25"), new BigDecimal("10.00"));

        when(fineSummaryService.summarizeAll()).thenReturn(summary);
        when(overdueFineService.ledger(FineStatus.UNPAID)).thenReturn(ledger);

        OverdueReportView report = service.buildOverdueReport();
        assertThat(report.overdueLoans()).extracting(OverdueLoanView::loanId)
                .containsExactly("LOAN-0001", "LOAN-0003", "LOAN-0002");
        assertThat(report.fineSummary()).isSameAs(summary);
    }
}
