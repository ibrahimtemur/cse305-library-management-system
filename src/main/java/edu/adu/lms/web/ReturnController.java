/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring MVC controller for barcode-only librarian desk return preview and PRG confirmation at /desk/return (LMS-010).
 */
package edu.adu.lms.web;

import edu.adu.lms.circulation.ReturnPreview;
import edu.adu.lms.circulation.ReturnRejectedException;
import edu.adu.lms.circulation.ReturnRequest;
import edu.adu.lms.circulation.ReturnResult;
import edu.adu.lms.circulation.ReturnService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/desk/return")
public class ReturnController {

    private final ReturnService returnService;

    public ReturnController(ReturnService returnService) {
        this.returnService = returnService;
    }

    @GetMapping
    public String showReturn(
            @RequestParam(required = false) String barcode,
            Model model
    ) {
        String trimmed = barcode == null ? "" : barcode.trim();
        model.addAttribute("returnForm", new ReturnRequest(trimmed));
        model.addAttribute("activeNav", "return");

        if (!trimmed.isEmpty()) {
            ReturnPreview preview = returnService.preview(trimmed);
            model.addAttribute("preview", preview);
        }
        return "desk/return";
    }

    @PostMapping
    public String submitReturn(
            @Valid @ModelAttribute("returnForm") ReturnRequest form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activeNav", "return");
            model.addAttribute("flashError", "Please enter a valid copy barcode (1–32 characters).");
            return "desk/return";
        }

        try {
            ReturnResult result = returnService.processReturn(form.getBarcode());
            String message;
            if (result.promotedToHold()) {
                message = "PLACE ON HOLD SHELF (" + result.loanId() + "): copy " + result.copyBarcode()
                        + " (" + result.bookTitle() + ") is now RESERVED for " + result.promotedMemberId()
                        + " (Reservation " + result.promotedReservationId()
                        + ", hold until " + result.promotedHoldUntil() + ").";
            } else {
                message = "Return confirmed (" + result.loanId() + "): copy " + result.copyBarcode()
                        + " (" + result.bookTitle() + ") is now AVAILABLE.";
            }
            if (result.fineAssessed()) {
                message += " Fine " + result.fineId() + " (" + result.fineAmount().toPlainString()
                        + " " + result.currency() + ", " + result.fineStatus() + ") recorded.";
            } else {
                message += " Returned on time — no fine accrued.";
            }
            redirectAttributes.addFlashAttribute("flashSuccess", message);
            redirectAttributes.addFlashAttribute("lastReceipt", result);
            return "redirect:/desk/return";
        } catch (ReturnRejectedException ex) {
            model.addAttribute("activeNav", "return");
            model.addAttribute("preview", returnService.preview(form.getBarcode()));
            model.addAttribute("flashError", "Return rejected: " + ex.getMessage());
            return "desk/return";
        }
    }
}
