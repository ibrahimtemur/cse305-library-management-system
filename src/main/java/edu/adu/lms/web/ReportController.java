/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring MVC controller serving the actionable overdue loans and unpaid fines report at /admin/reports/overdue (LMS-021).
 */
package edu.adu.lms.web;

import edu.adu.lms.admin.OperationalReportService;
import edu.adu.lms.admin.OverdueReportView;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/reports")
public class ReportController {

    private final OperationalReportService operationalReportService;

    public ReportController(OperationalReportService operationalReportService) {
        this.operationalReportService = operationalReportService;
    }

    @GetMapping("/overdue")
    public String overdueReport(Model model) {
        OverdueReportView report = operationalReportService.buildOverdueReport();
        model.addAttribute("report", report);
        model.addAttribute("activeNav", "reports");
        return "admin/overdue-report";
    }
}
