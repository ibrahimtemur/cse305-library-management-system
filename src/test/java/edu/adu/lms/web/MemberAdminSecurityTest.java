/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: RBAC security tests verifying only ROLE_LIBRARIAN may access /admin/members/** endpoints (LMS-006).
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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_member_web_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class MemberAdminSecurityTest {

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
    @DisplayName("RBAC: Unauthenticated ROLE_GUEST is redirected to /login on /admin/members/**")
    void guestRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/admin/members"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/admin/members/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(post("/admin/members").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("RBAC: ROLE_MEMBER is denied (403) on all /admin/members/** read and write endpoints")
    void memberDeniedAllMemberAdminEndpoints() throws Exception {
        MockHttpSession memberSession = login("SYN-STU-0001", "StudentPass2025!");
        Long id = memberRepository.findByMemberId("SYN-STU-0001").orElseThrow().getId();

        mockMvc.perform(get("/admin/members").session(memberSession)).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/members/new").session(memberSession)).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/members/" + id + "/edit").session(memberSession)).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/members").session(memberSession).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/members/" + id).session(memberSession).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/members/" + id + "/suspend").session(memberSession).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/members/" + id + "/reactivate").session(memberSession).with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("RBAC: ROLE_LIBRARIAN is permitted to access /admin/members")
    void librarianAllowedMemberDirectory() throws Exception {
        MockHttpSession librarianSession = login("syn-lib-0001", "StaffPass2025!");
        mockMvc.perform(get("/admin/members").session(librarianSession))
                .andExpect(status().isOk());
    }
}
