/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring MVC controller for librarian overdue loans and uncapped fine ledger console at /desk/fines (LMS-009).
 */
package edu.adu.lms.web;

import edu.adu.lms.circulation.FineLedgerView;
import edu.adu.lms.circulation.FineSyncResult;
import edu.adu.lms.circulation.OverdueFineService;
import edu.adu.lms.domain.enums.FineStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/desk/fines")
public class FinesController {

    private final OverdueFineService overdueFineService;

    public FinesController(OverdueFineService overdueFineService) {
        this.overdueFineService = overdueFineService;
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
