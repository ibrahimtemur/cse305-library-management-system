/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Placeholder landing routes per role for LMS-003 post-login verification (LMS-004/005 come later).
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

    @GetMapping("/me/account")
    public String memberAccount(@AuthenticationPrincipal LmsUserPrincipal principal, Model model) {
        model.addAttribute("principal", principal);
        model.addAttribute("activeNav", "account");
        return "member/account-placeholder";
    }

    @GetMapping("/catalog")
    public String catalogPlaceholder(@AuthenticationPrincipal LmsUserPrincipal principal, Model model) {
        model.addAttribute("principal", principal);
        model.addAttribute("activeNav", "catalog");
        return "catalog/placeholder";
    }
}
