/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring MVC controller serving the librarian operational KPI dashboard at /admin/dashboard (LMS-015).
 */
package edu.adu.lms.web;

import edu.adu.lms.admin.DashboardKpiView;
import edu.adu.lms.admin.DashboardService;
import edu.adu.lms.security.LmsUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/admin/dashboard")
    public String librarianDashboard(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            Model model
    ) {
        DashboardKpiView kpis = dashboardService.loadKpis();
        model.addAttribute("principal", principal);
        model.addAttribute("kpis", kpis);
        model.addAttribute("activeNav", "dashboard");
        return "admin/dashboard";
    }
}
