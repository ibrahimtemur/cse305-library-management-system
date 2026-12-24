/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Role landing route for librarian dashboard; member self-service moved to MemberAccountController (LMS-003, LMS-013).
 */
package edu.adu.lms.web;

import edu.adu.lms.security.LmsUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RoleLandingController {

    @GetMapping("/admin/dashboard")
    public String librarianDashboard(@AuthenticationPrincipal LmsUserPrincipal principal, Model model) {
        model.addAttribute("principal", principal);
        model.addAttribute("activeNav", "dashboard");
        return "admin/dashboard-placeholder";
    }
}
