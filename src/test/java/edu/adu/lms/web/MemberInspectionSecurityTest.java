/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: RBAC and security integration tests for librarian member inspection at /admin/members/{id} (LMS-013 AC-e, AC-f).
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
        "spring.datasource.url=jdbc:h2:mem:lms_member_inspection_sec_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class MemberInspectionSecurityTest {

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
    @DisplayName("AC-f: Librarian inspects academic staff member profile with quota 7, loans, and member list link")
    void librarianInspectsMemberAndSeesLinkInList() throws Exception {
        Member academic = memberRepository.findByMemberId("SYN-STF-0008").orElseThrow();
        MockHttpSession librarian = login("syn-lib-0001", "StaffPass2025!");

        mockMvc.perform(get("/admin/members/" + academic.getId()).session(librarian))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SYN-STF-0008")))
                .andExpect(content().string(containsString("ACADEMIC_STAFF")))
                .andExpect(content().string(containsString("/ 7")));

        mockMvc.perform(get("/admin/members")
                        .session(librarian)
                        .param("q", "SYN-STF-0008"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/admin/members/" + academic.getId())));
    }

    @Test
    @DisplayName("Librarian requesting unknown member PK gets 404")
    void librarianGets404ForUnknownMember() throws Exception {
        MockHttpSession librarian = login("syn-lib-0001", "StaffPass2025!");

        mockMvc.perform(get("/admin/members/999999").session(librarian))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("AC-e: Active and suspended members receive 403 on /admin/members/{id}")
    void membersForbiddenFromAdminInspection() throws Exception {
        Member target = memberRepository.findByMemberId("SYN-STU-0001").orElseThrow();
        MockHttpSession activeMember = login("SYN-STU-0001", "StudentPass2025!");
        MockHttpSession suspendedMember = login("SYN-STU-0018", "StudentPass2025!");

        mockMvc.perform(get("/admin/members/" + target.getId()).session(activeMember))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/members/" + target.getId()).session(suspendedMember))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Anonymous visitor is redirected to /login for /admin/members/{id}")
    void anonymousRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/admin/members/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }
}
