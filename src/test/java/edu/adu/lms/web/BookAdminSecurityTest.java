/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: RBAC security tests verifying ROLE_MEMBER gets 403 and ROLE_GUEST redirects to /login on /admin/books/** (LMS-005).
 */
package edu.adu.lms.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_auth_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class BookAdminSecurityTest {

    private static final String SEED_ISBN = "9780006172475";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("RBAC: ROLE_MEMBER receives 403 Forbidden on all /admin/books/** GET and POST endpoints")
    @WithUserDetails("SYN-STU-0001")
    void memberForbiddenOnAllBookAdminRoutes() throws Exception {
        mockMvc.perform(get("/admin/books/new")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/books/" + SEED_ISBN + "/edit")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/books/" + SEED_ISBN + "/copies")).andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/books").with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/books/" + SEED_ISBN).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/books/" + SEED_ISBN + "/delete").with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/books/" + SEED_ISBN + "/copies").with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/books/" + SEED_ISBN + "/copies/LMS-COPY-1001/status").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("RBAC: Unauthenticated ROLE_GUEST redirects to /login on /admin/books/**")
    void guestRedirectedToLogin() throws Exception {
        for (String url : new String[]{
                "/admin/books/new",
                "/admin/books/" + SEED_ISBN + "/edit",
                "/admin/books/" + SEED_ISBN + "/copies"
        }) {
            mockMvc.perform(get(url))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }
    }
}
