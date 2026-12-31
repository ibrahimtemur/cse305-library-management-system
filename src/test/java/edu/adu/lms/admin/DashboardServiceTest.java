/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Integration tests verifying DashboardService KPI totals match exact Seed v2 counts (LMS-015, ACT-S3-02).
 */
package edu.adu.lms.admin;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=false",
        "lms.reservation.scheduling.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_dashboard_kpi_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class DashboardServiceTest {

    @Autowired
    private DashboardService dashboardService;

    @Test
    @DisplayName("loadKpis returns exact Seed v2 catalog, copy, loan, member, fine, and reservation KPIs")
    void loadKpisMatchesSeedV2() {
        DashboardKpiView kpis = dashboardService.loadKpis();

        assertThat(kpis.totalBooks()).isEqualTo(782);
        assertThat(kpis.circulatingBooks()).isEqualTo(779);
        assertThat(kpis.referenceOnlyBooks()).isEqualTo(3);

        assertThat(kpis.totalCopies()).isEqualTo(1706);
        assertThat(kpis.availableCopies()).isEqualTo(1624);
        assertThat(kpis.loanedCopies()).isEqualTo(59);
        assertThat(kpis.maintenanceCopies()).isEqualTo(15);
        assertThat(kpis.lostCopies()).isEqualTo(5);
        assertThat(kpis.reservedCopies()).isEqualTo(3);

        assertThat(kpis.totalMembers()).isEqualTo(60);
        assertThat(kpis.activeMembers()).isEqualTo(55);
        assertThat(kpis.suspendedMembers()).isEqualTo(5);

        assertThat(kpis.activeLoans()).isEqualTo(59);
        assertThat(kpis.overdueActiveLoans()).isEqualTo(15);
        assertThat(kpis.dueSoonLoans()).isEqualTo(12);
        assertThat(kpis.onTimeLoans()).isEqualTo(32);

        assertThat(kpis.fineSummary().unpaidFineCount()).isEqualTo(26);
        assertThat(kpis.fineSummary().persistedUnpaidAmount()).isEqualByComparingTo("187.50");
        assertThat(kpis.fineSummary().pendingSyncDelta()).isEqualByComparingTo("0.00");
        assertThat(kpis.fineSummary().totalLiveUnpaidAmount()).isEqualByComparingTo("187.50");

        assertThat(kpis.readyHolds()).isEqualTo(3);
        assertThat(kpis.waitingReservations()).isEqualTo(19);
        assertThat(kpis.openReservations()).isEqualTo(22);
    }
}
