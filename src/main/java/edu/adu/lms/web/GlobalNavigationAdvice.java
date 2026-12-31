/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Controller advice supplying unread in-app notification count for the member top navigation bar (LMS-017).
 */
package edu.adu.lms.web;

import edu.adu.lms.circulation.NotificationService;
import edu.adu.lms.security.LmsUserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalNavigationAdvice {

    private final NotificationService notificationService;

    public GlobalNavigationAdvice(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @ModelAttribute("unreadNotificationCount")
    public long unreadNotificationCount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LmsUserPrincipal principal && !principal.isLibrarian()) {
            return notificationService.countUnread(principal.getPrincipalKey());
        }
        return 0;
    }
}
