/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring MVC controller for librarian overdue fine ledger, sync, and fine payment/waiver settlement (LMS-009, LMS-011).
 */
package edu.adu.lms.web;

import edu.adu.lms.circulation.FineDetailView;
import edu.adu.lms.circulation.FineLedgerView;
import edu.adu.lms.circulation.FineSettlementRejectedException;
import edu.adu.lms.circulation.FineSettlementResult;
import edu.adu.lms.circulation.FineSettlementService;
import edu.adu.lms.circulation.FineSyncResult;
import edu.adu.lms.circulation.OverdueFineService;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.security.LmsUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/desk/fines")
public class FinesController {

    private final OverdueFineService overdueFineService;
    private final FineSettlementService fineSettlementService;

    public FinesController(
            OverdueFineService overdueFineService,
            FineSettlementService fineSettlementService
    ) {
        this.overdueFineService = overdueFineService;
        this.fineSettlementService = fineSettlementService;
    }

    @GetMapping
    public String listFines(
            @RequestParam(required = false) String status,
            Model model
    ) {
        FineStatus filter = parseStatus(status);
        FineLedgerView ledger = overdueFineService.ledger(filter);
        model.addAttribute("ledger", ledger);
        model.addAttribute("selectedStatus", ledger.activeFilter());
        model.addAttribute("activeNav", "fines");
        return "desk/overdue-fines";
    }

    @PostMapping("/sync")
    public String syncOverdueFines(RedirectAttributes redirectAttributes) {
        FineSyncResult result = overdueFineService.syncActiveOverdue();
        String message = "Overdue fines synchronized: "
                + result.created() + " created, "
                + result.updated() + " updated, "
                + result.unchanged() + " already up to date";
        if (result.skippedSettled() > 0) {
            message += ", " + result.skippedSettled() + " settled record(s) preserved";
        }
        redirectAttributes.addFlashAttribute("flashSuccess", message + ".");
        return "redirect:/desk/fines";
    }

    @GetMapping("/{fineId}/settle")
    public String showSettlePage(
            @PathVariable String fineId,
            @RequestParam(required = false) String returnTo,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            FineDetailView detail = fineSettlementService.loadDetail(fineId);
            model.addAttribute("fine", detail);
            model.addAttribute("returnTo", safeReturnTo(returnTo));
            model.addAttribute("activeNav", "fines");
            return "desk/fine-settle";
        } catch (FineSettlementRejectedException ex) {
            redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
            return "redirect:/desk/fines";
        }
    }

    @PostMapping("/{fineId}/pay")
    public String payFine(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @PathVariable String fineId,
            @RequestParam(required = false) String returnTo,
            RedirectAttributes redirectAttributes
    ) {
        String destination = safeReturnTo(returnTo);
        try {
            FineSettlementResult result = fineSettlementService.payFine(fineId, principal.getPrincipalKey());
            redirectAttributes.addFlashAttribute("flashSuccess", buildSettlementMessage(result));
            return "redirect:" + destination;
        } catch (FineSettlementRejectedException ex) {
            redirectAttributes.addFlashAttribute("flashError", "Payment rejected: " + ex.getMessage());
            return "redirect:/desk/fines/" + fineId + "/settle";
        }
    }

    @PostMapping("/{fineId}/waive")
    public String waiveFine(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @PathVariable String fineId,
            @RequestParam(required = false) String returnTo,
            RedirectAttributes redirectAttributes
    ) {
        String destination = safeReturnTo(returnTo);
        try {
            FineSettlementResult result = fineSettlementService.waiveFine(fineId, principal.getPrincipalKey());
            redirectAttributes.addFlashAttribute("flashSuccess", buildSettlementMessage(result));
            return "redirect:" + destination;
        } catch (FineSettlementRejectedException ex) {
            redirectAttributes.addFlashAttribute("flashError", "Waiver rejected: " + ex.getMessage());
            return "redirect:/desk/fines/" + fineId + "/settle";
        }
    }

    private String buildSettlementMessage(FineSettlementResult result) {
        String action = result.newStatus() == FineStatus.PAID ? "paid" : "waived";
        String msg = "Fine " + result.fineId() + " (" + result.amount().toPlainString() + " " + result.currency()
                + ") marked as " + result.newStatus().name() + " (" + action + ") on " + result.settledOn()
                + " by " + result.settledByUsername() + ".";
        if (result.memberUnblocked()) {
            msg += " Member " + result.memberId() + " is now clear of fine and overdue blocks (BR-011).";
        } else if (result.remainingUnpaidFineCount() > 0) {
            msg += " Member " + result.memberId() + " still has " + result.remainingUnpaidFineCount() + " unpaid fine(s).";
        }
        return msg;
    }

    private String safeReturnTo(String raw) {
        if (raw == null || raw.isBlank()) {
            return "/desk/fines";
        }
        String trimmed = raw.trim();
        if (!trimmed.startsWith("/") || trimmed.startsWith("//") || trimmed.contains("\\")) {
            return "/desk/fines";
        }
        if (trimmed.equals("/desk/fines")
                || trimmed.startsWith("/desk/fines?")
                || trimmed.equals("/admin/reports/overdue")
                || trimmed.matches("^/admin/members/\\d+$")) {
            return trimmed;
        }
        return "/desk/fines";
    }

    private FineStatus parseStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "UNPAID" -> FineStatus.UNPAID;
            case "PAID" -> FineStatus.PAID;
            case "WAIVED" -> FineStatus.WAIVED;
            default -> null;
        };
    }
}
