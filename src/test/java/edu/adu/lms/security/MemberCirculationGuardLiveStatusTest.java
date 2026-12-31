/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies ACT-S2-01 (REV-S1-003): fail-closed guard fallback and live mid-session Member.status check.
 */
package edu.adu.lms.security;

import edu.adu.lms.admin.MemberAdminService;
import edu.adu.lms.domain.Member;
import edu.adu.lms.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_auth_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
@Transactional
class MemberCirculationGuardLiveStatusTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberCirculationGuard memberCirculationGuard;

    @Autowired
    private MemberAdminService memberAdminService;

    @Autowired
    private MemberRepository memberRepository;

    @Test
    @DisplayName("ACT-S2-01: Non-LmsUserPrincipal ROLE_MEMBER authentication fails closed")
    void nonLmsUserPrincipalFailsClosed() {
        User foreignPrincipal = new User(
                "SYN-STU-0001", "ignored", List.of(new SimpleGrantedAuthority("ROLE_MEMBER")));
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                foreignPrincipal, null, foreignPrincipal.getAuthorities());
        RequestAuthorizationContext context = new RequestAuthorizationContext(new MockHttpServletRequest());

        AuthorizationResult decision = memberCirculationGuard.activeMemberAuthorizationManager()
                .authorize(() -> auth, context);

        assertThat(decision).isNotNull();
        assertThat(decision.isGranted()).isFalse();
    }

    @Test
    @DisplayName("ACT-S2-01: Suspending an already-authenticated member immediately blocks circulation (403) while keeping /me/account readable (BR-011)")
    void liveSuspensionBlocksActiveSessionWithoutForcedLogout() throws Exception {
        Member member = memberRepository.findByMemberId("SYN-STU-0001").orElseThrow();

        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "SYN-STU-0001")
                        .param("password", "StudentPass2025!"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession memberSession = (MockHttpSession) loginResult.getRequest().getSession(false);

        int beforeStatus = mockMvc.perform(post("/me/reservations")
                        .session(memberSession)
                        .with(csrf())
                        .param("isbn13", "9780132350884"))
                .andReturn().getResponse().getStatus();
        assertThat(beforeStatus).isNotEqualTo(403);

        memberAdminService.suspend(member.getId());

        mockMvc.perform(post("/me/loans/LOAN-0001/renew").session(memberSession).with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/me/reservations").session(memberSession).with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/me/account").session(memberSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SUSPENDED")))
                .andExpect(content().string(containsString("BR-011")));

        memberAdminService.reactivate(member.getId());

        int afterReactivateStatus = mockMvc.perform(post("/me/reservations")
                        .session(memberSession)
                        .with(csrf())
                        .param("isbn13", "9780132350884"))
                .andReturn().getResponse().getStatus();
        assertThat(afterReactivateStatus).isNotEqualTo(403);
    }
}
