/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: RBAC, CSRF, and suspended-member security tests for loan renewal endpoints (LMS-014, BR-011).
 */
package edu.adu.lms.web;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "lms.reservation.scheduling.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_loan_renewal_sec_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class LoanRenewalSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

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
    @DisplayName("Anonymous renewal requests redirect to /login")
    void anonymousRedirected() throws Exception {
        mockMvc.perform(post("/me/loans/LOAN-0001/renew").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(post("/desk/loans/LOAN-0001/renew").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("ROLE_MEMBER gets 403 on /desk/loans/** and missing CSRF gets 403 on /me/loans/**")
    void memberDeniedDeskAndMissingCsrf() throws Exception {
        MockHttpSession memberSession = login("SYN-STU-0001", "StudentPass2025!");

        mockMvc.perform(post("/desk/loans/LOAN-0001/renew").session(memberSession).with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/me/loans/LOAN-0001/renew").session(memberSession))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("SUSPENDED member gets 403 on /me/loans/{id}/renew via MemberCirculationGuard (BR-011)")
    void suspendedMemberForbiddenOnRenew() throws Exception {
        Member suspended = memberRepository.findByStatus(MemberStatus.SUSPENDED).get(0);
        String password = switch (suspended.getMemberType()) {
            case STUDENT -> "StudentPass2025!";
            case ACADEMIC_STAFF -> "FacultyPass2025!";
            case ADMINISTRATIVE_STAFF -> "AdminStaffPass2025!";
        };
        MockHttpSession session = login(suspended.getMemberId(), password);

        mockMvc.perform(post("/me/loans/LOAN-0001/renew").session(session).with(csrf()))
                .andExpect(status().isForbidden());
    }
}
