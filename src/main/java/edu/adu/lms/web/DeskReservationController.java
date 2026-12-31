/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring MVC controller for librarian reservation queue console, cancellation, and hold expiry at /desk/reservations (LMS-017, LMS-012).
 */
package edu.adu.lms.web;

import edu.adu.lms.circulation.ReservationExpiryService;
import edu.adu.lms.circulation.ReservationRejectedException;
import edu.adu.lms.circulation.ReservationService;
import edu.adu.lms.domain.Reservation;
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

import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/desk/reservations")
public class DeskReservationController {

    private final ReservationService reservationService;
    private final ReservationExpiryService reservationExpiryService;

    public DeskReservationController(
            ReservationService reservationService,
            ReservationExpiryService reservationExpiryService
    ) {
        this.reservationService = reservationService;
        this.reservationExpiryService = reservationExpiryService;
    }

    @GetMapping
    public String listReservations(
            @RequestParam(required = false, defaultValue = "OPEN") String status,
            Model model
    ) {
        String filter = status == null || status.isBlank() ? "OPEN" : status.trim().toUpperCase(Locale.ROOT);
        List<Reservation> reservations = reservationService.listAllForDesk(filter);
        model.addAttribute("reservations", reservations);
        model.addAttribute("selectedStatus", filter);
        model.addAttribute("activeNav", "reservations");
        return "desk/reservations";
    }

    @PostMapping
    public String placeReservationForMember(
            @RequestParam String memberId,
            @RequestParam String isbn13,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Reservation created = reservationService.placeReservation(memberId, isbn13);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Reservation " + created.getReservationId() + " placed for "
                            + created.getMember().getMemberId() + " on '"
                            + created.getBook().getTitle() + "' (queue position #"
                            + created.getQueuePosition() + ")."
            );
        } catch (ReservationRejectedException ex) {
            redirectAttributes.addFlashAttribute("flashError", "Reservation rejected: " + ex.getMessage());
        }
        return "redirect:/desk/reservations";
    }

    @PostMapping("/{reservationId}/cancel")
    public String cancelReservation(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @PathVariable String reservationId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Reservation cancelled = reservationService.cancelReservation(
                    reservationId, null, principal.getPrincipalKey()
            );
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Reservation " + cancelled.getReservationId() + " cancelled by "
                            + principal.getPrincipalKey() + "."
            );
        } catch (ReservationRejectedException ex) {
            redirectAttributes.addFlashAttribute("flashError", "Cannot cancel reservation: " + ex.getMessage());
        }
        return "redirect:/desk/reservations";
    }

    @PostMapping("/expire")
    public String runExpiryCheck(RedirectAttributes redirectAttributes) {
        int expiredCount = reservationExpiryService.expireOverdueHolds();
        redirectAttributes.addFlashAttribute(
                "flashSuccess",
                "Hold expiry check complete: " + expiredCount + " expired READY hold(s) processed."
        );
        return "redirect:/desk/reservations";
    }
}
