/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies LMS-003 AC-e (BR-011): SUSPENDED members can log in while borrow/renew/reserve stay blocked.
 */
package edu.adu.lms.security;

import edu.adu.lms.domain.enums.MemberStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_auth_suspended;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class SuspendedMemberAuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberCirculationGuard memberCirculationGuard;

    @Test
    @DisplayName("AC-e: SUSPENDED member SYN-STU-0018 logs in successfully and sees BR-011 suspension banner")
    void suspendedMemberLogsInAndSeesBanner() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "SYN-STU-0018")
                        .param("password", "StudentPass2025!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/me/account"))
                .andExpect(authenticated().withUsername("SYN-STU-0018").withRoles("MEMBER"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/me/account").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SUSPENDED")))
                .andExpect(content().string(containsString("BR-011")));
    }

    @Test
    @DisplayName("AC-e: SUSPENDED member is blocked (403) from borrowing, renewing, and reserving")
    void suspendedMemberCirculationEndpointsBlocked() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "SYN-STU-0018")
                        .param("password", "StudentPass2025!"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession suspendedSession = (MockHttpSession) result.getRequest().getSession(false);

        mockMvc.perform(post("/desk/checkout").session(suspendedSession).with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/me/loans/LOAN-0001/renew").session(suspendedSession).with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/me/reservations").session(suspendedSession).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC-e: MemberCirculationGuard allows ACTIVE and blocks SUSPENDED for borrow, renew, and reserve")
    void circulationGuardEnforcesBr011() {
        assertThat(memberCirculationGuard.canBorrow(MemberStatus.ACTIVE)).isTrue();
        assertThat(memberCirculationGuard.canRenew(MemberStatus.ACTIVE)).isTrue();
        assertThat(memberCirculationGuard.canReserve(MemberStatus.ACTIVE)).isTrue();

        assertThat(memberCirculationGuard.canBorrow(MemberStatus.SUSPENDED)).isFalse();
        assertThat(memberCirculationGuard.canRenew(MemberStatus.SUSPENDED)).isFalse();
        assertThat(memberCirculationGuard.canReserve(MemberStatus.SUSPENDED)).isFalse();
    }
}
