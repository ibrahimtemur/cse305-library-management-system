/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: RBAC and CSRF security tests for LMS-011 fine settlement routes.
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
        "spring.datasource.url=jdbc:h2:mem:lms_fine_settle_sec_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class FineSettlementSecurityTest {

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
    @DisplayName("Anonymous users are redirected to /login for settlement GET/POST routes")
    void anonymousRedirected() throws Exception {
        mockMvc.perform(get("/desk/fines/FINE-0001/settle"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(post("/desk/fines/FINE-0001/pay").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(post("/desk/fines/FINE-0001/waive").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("ROLE_MEMBER receives 403 Forbidden on fine settlement routes")
    void memberForbidden() throws Exception {
        MockHttpSession memberSession = login("syn-stu-0001@synthetic.lms.local", "StudentPass2025!");

        mockMvc.perform(get("/desk/fines/FINE-0001/settle").session(memberSession))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/desk/fines/FINE-0001/pay").session(memberSession).with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/desk/fines/FINE-0001/waive").session(memberSession).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ROLE_LIBRARIAN POST /pay and /waive without CSRF token receive 403 Forbidden")
    void librarianMissingCsrfForbidden() throws Exception {
        MockHttpSession libSession = login("syn-lib-0001", "StaffPass2025!");

        mockMvc.perform(post("/desk/fines/FINE-0001/pay").session(libSession))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/desk/fines/FINE-0001/waive").session(libSession))
                .andExpect(status().isForbidden());
    }
}
