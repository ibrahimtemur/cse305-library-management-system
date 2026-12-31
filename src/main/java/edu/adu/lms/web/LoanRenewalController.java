/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring MVC controller for member and librarian loan renewal endpoints (LMS-014, BR-004, BR-005).
 */
package edu.adu.lms.web;

import edu.adu.lms.circulation.LoanRenewalRejectedException;
import edu.adu.lms.circulation.LoanRenewalResult;
import edu.adu.lms.circulation.LoanRenewalService;
import edu.adu.lms.security.LmsUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoanRenewalController {

    private final LoanRenewalService loanRenewalService;

    public LoanRenewalController(LoanRenewalService loanRenewalService) {
        this.loanRenewalService = loanRenewalService;
    }

    @PostMapping("/me/loans/{loanId}/renew")
    public String renewOwnLoan(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @PathVariable String loanId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            LoanRenewalResult result = loanRenewalService.renewForMember(loanId, principal.getPrincipalKey());
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Loan " + result.loanId() + " for '" + result.bookTitle()
                            + "' renewed once. New due date: " + result.newDueDate()
                            + " (30-day cooldown applies after return, BR-006)."
            );
        } catch (LoanRenewalRejectedException ex) {
            redirectAttributes.addFlashAttribute("flashError", "Renewal rejected: " + ex.getMessage());
        }
        return "redirect:/me/account";
    }

    @PostMapping("/desk/loans/{loanId}/renew")
    public String renewLoanAtDesk(
            @PathVariable String loanId,
            @RequestParam(required = false) String returnTo,
            RedirectAttributes redirectAttributes
    ) {
        String destination = safeReturnTo(returnTo);
        try {
            LoanRenewalResult result = loanRenewalService.renewForDesk(loanId);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Loan " + result.loanId() + " (" + result.memberId()
                            + ") renewed once. New due date: " + result.newDueDate()
                            + " (30-day cooldown applies after return, BR-006)."
            );
        } catch (LoanRenewalRejectedException ex) {
            redirectAttributes.addFlashAttribute("flashError", "Renewal rejected: " + ex.getMessage());
        }
        return "redirect:" + destination;
    }

    private String safeReturnTo(String raw) {
        if (raw == null || raw.isBlank()) {
            return "/admin/dashboard";
        }
        String trimmed = raw.trim();
        if (!trimmed.startsWith("/") || trimmed.startsWith("//") || trimmed.contains("\\")) {
            return "/admin/dashboard";
        }
        if (trimmed.equals("/admin/dashboard")
                || trimmed.equals("/desk/return")
                || trimmed.matches("^/admin/members/\\d+$")) {
            return trimmed;
        }
        return "/admin/dashboard";
    }
}
