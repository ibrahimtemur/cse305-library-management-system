/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc tests for /me/account self-service portal, IDOR isolation, BR-011 banner, and Sprint 3 boundaries (LMS-013).
 */
package edu.adu.lms.web;

import edu.adu.lms.domain.Member;
import edu.adu.lms.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_member_account_web_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class MemberAccountControllerTest {

    private static final Pattern SPRINT3_MUTATION_FORM = Pattern.compile(
            "action\\s*=\\s*\"[^\"]*(/renew|/cancel|/settle|/pay|/waive|/lost)[^\"]*\"",
            Pattern.CASE_INSENSITIVE
    );

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    private MockHttpSession loginAsMember(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", username)
                        .param("password", "StudentPass2025!"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    @DisplayName("Active member SYN-STU-0032 sees own loans, history, fines, and read-only reservations on /me/account")
    void activeMemberSeesOwnFullAccount() throws Exception {
        MockHttpSession session = loginAsMember("SYN-STU-0032");

        String html = mockMvc.perform(get("/me/account").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SYN-STU-0032")))
                .andExpect(content().string(containsString("RES-0004")))
                .andExpect(content().string(containsString("FINE-0015")))
                .andExpect(content().string(containsString("PAID")))
                .andExpect(content().string(containsString("WAITING")))
                .andExpect(content().string(containsString("/me/reservations/RES-0004/cancel")))
                .andExpect(content().string(containsString("_csrf")))
                .andExpect(content().string(not(containsString("LMS-003 placeholder"))))
                .andReturn().getResponse().getContentAsString();

        assertThat(html).contains("in-app hold notifications");
    }

    @Test
    @DisplayName("AC-e (BR-001 IDOR): query params cannot switch /me/account to another member")
    void queryParamOverridesDoNotLeakAnotherMembersData() throws Exception {
        Member other = memberRepository.findByMemberId("SYN-STF-0008").orElseThrow();
        MockHttpSession session = loginAsMember("SYN-STU-0001");

        mockMvc.perform(get("/me/account")
                        .session(session)
                        .param("memberId", other.getMemberId())
                        .param("id", String.valueOf(other.getId())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SYN-STU-0001")))
                .andExpect(content().string(not(containsString("SYN-STF-0008"))))
                .andExpect(content().string(not(containsString(other.getEmail()))));
    }

    @Test
    @DisplayName("BR-011: SUSPENDED member SYN-STU-0018 views /me/account with suspension alert")
    void suspendedMemberSeesBr011Banner() throws Exception {
        MockHttpSession session = loginAsMember("SYN-STU-0018");

        mockMvc.perform(get("/me/account").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SYN-STU-0018")))
                .andExpect(content().string(containsString("SUSPENDED")))
                .andExpect(content().string(containsString("BR-011")));
    }

    @Test
    @DisplayName("Active member SYN-STU-0001 sees unpaid fine balance in TRY")
    void memberWithUnpaidFineSeesBalance() throws Exception {
        MockHttpSession session = loginAsMember("SYN-STU-0001");

        mockMvc.perform(get("/me/account").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FINE-0037")))
                .andExpect(content().string(containsString("13.25")))
                .andExpect(content().string(containsString("UNPAID")));
    }
}
