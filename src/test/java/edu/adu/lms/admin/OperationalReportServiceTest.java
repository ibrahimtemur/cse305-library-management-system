/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Integration tests verifying OperationalReportService sorting and KPI consistency with DashboardService (LMS-021, ACT-S3-02).
 */
package edu.adu.lms.admin;

import edu.adu.lms.circulation.OverdueLoanView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=false",
        "lms.reservation.scheduling.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_operational_report_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class OperationalReportServiceTest {

    @Autowired
    private OperationalReportService operationalReportService;

    @Autowired
    private DashboardService dashboardService;

    @Test
    @DisplayName("Overdue report orders active overdue loans by overdueDays DESC and matches Dashboard KPIs identically")
    void reportMatchesDashboardAndOrdersOverdueDesc() {
        DashboardKpiView kpis = dashboardService.loadKpis();
        OverdueReportView report = operationalReportService.buildOverdueReport();

        assertThat(report.overdueLoans()).hasSize(15);
        assertThat(report.unpaidFines()).hasSize(26);
        assertThat(report.fineSummary().activeOverdueCount()).isEqualTo(kpis.overdueActiveLoans());
        assertThat(report.fineSummary().unpaidFineCount()).isEqualTo(kpis.fineSummary().unpaidFineCount());
        assertThat(report.fineSummary().totalLiveUnpaidAmount())
                .isEqualByComparingTo(kpis.fineSummary().totalLiveUnpaidAmount());

        List<Integer> days = report.overdueLoans().stream()
                .map(OverdueLoanView::overdueDays)
                .toList();
        for (int i = 1; i < days.size(); i++) {
            assertThat(days.get(i - 1)).isGreaterThanOrEqualTo(days.get(i));
        }
    }
}
