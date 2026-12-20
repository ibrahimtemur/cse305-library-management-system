/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: RBAC and CSRF security tests verifying only ROLE_LIBRARIAN may access /desk/fines (LMS-009).
 */
package edu.adu.lms.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_fines_web_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class FinesSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    private MockHttpSession login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", username)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    @DisplayName("Anonymous users are redirected to /login for GET /desk/fines and POST /desk/fines/sync")
    void anonymousRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/desk/fines"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(post("/desk/fines/sync").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("ROLE_MEMBER receives 403 Forbidden for GET /desk/fines and POST /desk/fines/sync")
    void memberForbidden() throws Exception {
        MockHttpSession session = login("syn-stu-0001@synthetic.lms.local", "StudentPass2025!");

        mockMvc.perform(get("/desk/fines").session(session))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/desk/fines/sync").session(session).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ROLE_LIBRARIAN POST /desk/fines/sync without CSRF token is rejected with 403")
    void librarianPostWithoutCsrfForbidden() throws Exception {
        MockHttpSession session = login("syn-lib-0001", "StaffPass2025!");

        mockMvc.perform(post("/desk/fines/sync").session(session))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ROLE_LIBRARIAN GET /desk/fines succeeds with 200")
    void librarianAllowed() throws Exception {
        MockHttpSession session = login("syn-lib-0001", "StaffPass2025!");

        mockMvc.perform(get("/desk/fines").session(session))
                .andExpect(status().isOk());
    }
}
