/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Enforces BR-011 borrowing, renewal, and reservation blocks for SUSPENDED members.
 */
package edu.adu.lms.security;

import edu.adu.lms.domain.enums.MemberStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

@Component
public class MemberCirculationGuard {

    public boolean canBorrow(MemberStatus status) {
        return status == MemberStatus.ACTIVE;
    }

    public boolean canRenew(MemberStatus status) {
        return status == MemberStatus.ACTIVE;
    }

    public boolean canReserve(MemberStatus status) {
        return status == MemberStatus.ACTIVE;
    }

    public AuthorizationManager<RequestAuthorizationContext> activeMemberAuthorizationManager() {
        return (authenticationSupplier, context) -> {
            Authentication authentication = authenticationSupplier.get();
            if (authentication == null
                    || !authentication.isAuthenticated()
                    || authentication instanceof AnonymousAuthenticationToken) {
                return new AuthorizationDecision(false);
            }
            boolean isMember = authentication.getAuthorities().stream()
                    .anyMatch(authority -> "ROLE_MEMBER".equals(authority.getAuthority()));
            if (!isMember) {
                return new AuthorizationDecision(false);
            }
            Object principal = authentication.getPrincipal();
            if (principal instanceof LmsUserPrincipal lmsPrincipal) {
                return new AuthorizationDecision(!lmsPrincipal.isSuspended());
            }
            return new AuthorizationDecision(true);
        };
    }
}
