/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Role-based post-login redirect handler (ROLE_LIBRARIAN -> /admin/dashboard, ROLE_MEMBER -> /me/account).
 */
package edu.adu.lms.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RoleBasedAuthSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        boolean isLibrarian = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_LIBRARIAN".equals(a.getAuthority()));
        if (isLibrarian) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            return;
        }
        boolean isMember = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_MEMBER".equals(a.getAuthority()));
        if (isMember) {
            response.sendRedirect(request.getContextPath() + "/me/account");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/");
    }
}
