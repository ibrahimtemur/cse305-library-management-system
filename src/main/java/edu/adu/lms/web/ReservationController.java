/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring MVC controller for member self-service reservations and in-app hold notifications (LMS-017, LMS-012).
 */
package edu.adu.lms.web;

import edu.adu.lms.circulation.NotificationService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReservationController {

    private final ReservationService reservationService;
    private final NotificationService notificationService;

    public ReservationController(
            ReservationService reservationService,
            NotificationService notificationService
    ) {
        this.reservationService = reservationService;
        this.notificationService = notificationService;
    }

    @PostMapping("/me/reservations")
    public String placeReservation(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @RequestParam String isbn13,
            RedirectAttributes redirectAttributes
    ) {
        String cleanIsbn = isbn13 == null ? "" : isbn13.trim();
        try {
            Reservation created = reservationService.placeReservation(principal.getPrincipalKey(), cleanIsbn);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Reservation " + created.getReservationId() + " placed for '"
                            + created.getBook().getTitle() + "' (queue position #"
                            + created.getQueuePosition() + "). You will receive an in-app notification when ready."
            );
            return "redirect:/catalog/" + cleanIsbn;
        } catch (ReservationRejectedException ex) {
            redirectAttributes.addFlashAttribute("flashError", "Reservation rejected: " + ex.getMessage());
            return cleanIsbn.isEmpty() ? "redirect:/catalog" : "redirect:/catalog/" + cleanIsbn;
        }
    }

    @PostMapping("/me/reservations/{reservationId}/cancel")
    public String cancelOwnReservation(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @PathVariable String reservationId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Reservation cancelled = reservationService.cancelReservation(
                    reservationId, principal.getPrincipalKey(), null
            );
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Reservation " + cancelled.getReservationId() + " cancelled."
            );
        } catch (ReservationRejectedException ex) {
            redirectAttributes.addFlashAttribute("flashError", "Cannot cancel reservation: " + ex.getMessage());
        }
        return "redirect:/me/account";
    }

    @GetMapping("/me/notifications")
    public String viewNotifications(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            Model model
    ) {
        model.addAttribute("notifications", notificationService.listForMember(principal.getPrincipalKey()));
        model.addAttribute("unreadCount", notificationService.countUnread(principal.getPrincipalKey()));
        model.addAttribute("activeNav", "notifications");
        return "member/notifications";
    }

    @PostMapping("/me/notifications/{notificationId}/read")
    public String markNotificationRead(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @PathVariable String notificationId,
            @RequestParam(required = false) String returnTo,
            RedirectAttributes redirectAttributes
    ) {
        boolean updated = notificationService.markRead(notificationId, principal.getPrincipalKey());
        if (updated) {
            redirectAttributes.addFlashAttribute("flashSuccess", "Notification marked as read.");
        } else {
            redirectAttributes.addFlashAttribute("flashError", "Notification not found.");
        }
        if ("account".equals(returnTo)) {
            return "redirect:/me/account";
        }
        return "redirect:/me/notifications";
    }
}
