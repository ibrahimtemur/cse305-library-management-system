/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring MVC controller for librarian desk checkout preview and transactional submission (LMS-007).
 */
package edu.adu.lms.web;

import edu.adu.lms.circulation.CheckoutRejectedException;
import edu.adu.lms.circulation.CheckoutRequest;
import edu.adu.lms.circulation.CheckoutResult;
import edu.adu.lms.circulation.CheckoutService;
import edu.adu.lms.circulation.EligibilityReport;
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
@RequestMapping("/desk/checkout")
public class CirculationDeskController {

    private final CheckoutService checkoutService;

    public CirculationDeskController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @GetMapping
    public String showCheckout(
            @RequestParam(required = false) String memberId,
            @RequestParam(required = false) String barcode,
            Model model
    ) {
        CheckoutRequest form = new CheckoutRequest(
                memberId == null ? "" : memberId.trim(),
                barcode == null ? "" : barcode.trim()
        );
        model.addAttribute("checkoutForm", form);
        model.addAttribute("activeNav", "checkout");

        if (isNonBlank(form.getMemberId()) || isNonBlank(form.getBarcode())) {
            EligibilityReport preview = checkoutService.evaluate(form.getMemberId(), form.getBarcode());
            model.addAttribute("preview", preview);
            if (!preview.getViolations().isEmpty()) {
                model.addAttribute("violations", preview.getViolations());
            }
        }
        return "desk/checkout";
    }

    @PostMapping
    public String submitCheckout(
            @Valid @ModelAttribute("checkoutForm") CheckoutRequest form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activeNav", "checkout");
            model.addAttribute("flashError", "Please enter both a valid Member ID and Copy Barcode.");
            if (isNonBlank(form.getMemberId()) || isNonBlank(form.getBarcode())) {
                model.addAttribute("preview", checkoutService.evaluate(form.getMemberId(), form.getBarcode()));
            }
            return "desk/checkout";
        }

        try {
            CheckoutResult result = checkoutService.checkout(form.getMemberId(), form.getBarcode());
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Checkout confirmed (" + result.loanId() + "): copy " + result.copyBarcode()
                            + " (" + result.bookTitle() + ") issued to " + result.memberFullName()
                            + " (" + result.memberId() + "). Due " + result.dueDate() + "."
            );
            redirectAttributes.addFlashAttribute("lastReceipt", result);
            return "redirect:/desk/checkout";
        } catch (CheckoutRejectedException ex) {
            EligibilityReport preview = checkoutService.evaluate(form.getMemberId(), form.getBarcode());
            model.addAttribute("activeNav", "checkout");
            model.addAttribute("preview", preview);
            model.addAttribute("violations", ex.getViolations());
            model.addAttribute("flashError", "Checkout rejected: " + ex.getViolations().size()
                    + " eligibility violation(s) found. Nothing was saved.");
            return "desk/checkout";
        }
    }

    private boolean isNonBlank(String value) {
        return value != null && !value.isBlank();
    }
}
