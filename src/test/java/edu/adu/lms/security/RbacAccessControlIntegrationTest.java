/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies LMS-003 AC-d RBAC route matrix for ROLE_LIBRARIAN, ROLE_MEMBER, and ROLE_GUEST.
 */
package edu.adu.lms.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_auth_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class RbacAccessControlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("AC-d: ROLE_GUEST can open /login and static CSS while protected routes redirect to /login")
    void guestAccessFollowsBr001Matrix() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ADU Library Management System")))
                .andExpect(content().string(containsString("_csrf")))
                .andExpect(content().string(containsString("SYN-ADM-0001")));

        mockMvc.perform(get("/css/lms.css"))
                .andExpect(status().isOk());

        for (String protectedUrl : new String[]{
                "/",
                "/catalog",
                "/me/account",
                "/admin/dashboard",
                "/admin/books/new",
                "/admin/members",
                "/desk/checkout",
                "/desk/return",
                "/desk/fines/FINE-0001/settle"
        }) {
            mockMvc.perform(get(protectedUrl))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }
    }

    @Test
    @DisplayName("AC-d: ROLE_MEMBER is denied (403) on librarian CRUD, member management, desk, and settlement URLs")
    void memberDeniedLibrarianEndpoints() throws Exception {
        MockHttpSession memberSession = loginAndGetSession("SYN-STU-0001", "StudentPass2025!");

        for (String librarianUrl : new String[]{
                "/admin/dashboard",
                "/admin/books/new",
                "/admin/members",
                "/desk/checkout",
                "/desk/return",
                "/desk/fines/FINE-0001/settle"
        }) {
            mockMvc.perform(get(librarianUrl).session(memberSession))
                    .andExpect(status().isForbidden());
        }

        mockMvc.perform(post("/admin/books").session(memberSession).with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/desk/checkout").session(memberSession).with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/catalog").session(memberSession))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("AC-d: ROLE_LIBRARIAN can access dashboard and catalog routes")
    void librarianAllowedDashboardAndCatalog() throws Exception {
        MockHttpSession librarianSession = loginAndGetSession("syn-lib-0001", "StaffPass2025!");

        mockMvc.perform(get("/admin/dashboard").session(librarianSession))
                .andExpect(status().isOk());

        mockMvc.perform(get("/catalog").session(librarianSession))
                .andExpect(status().isOk());
    }

    private MockHttpSession loginAndGetSession(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", username)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
