/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc integration tests for MemberAdminController CRUD, validation, CSRF, and PRG flows (LMS-006).
 */
package edu.adu.lms.web;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.MemberRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:lms_member_web_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
@Transactional
class MemberAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    private MockHttpSession loginAsLibrarian() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "syn-lib-0001")
                        .param("password", "StaffPass2025!"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    @DisplayName("Member list renders summary stats, search/filter, and empty state without stale LMS-005 sidebar label")
    void memberListSupportsSearchFilterAndEmptyState() throws Exception {
        MockHttpSession session = loginAsLibrarian();

        mockMvc.perform(get("/admin/members").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Library Members")))
                .andExpect(content().string(containsString("SYN-ADM-0001")))
                .andExpect(content().string(not(containsString("Add Book (LMS-005)"))));

        mockMvc.perform(get("/admin/members").session(session)
                        .param("q", "SYN-STU-0001"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SYN-STU-0001")));

        mockMvc.perform(get("/admin/members").session(session)
                        .param("status", "SUSPENDED"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SYN-STU-0018")));

        mockMvc.perform(get("/admin/members").session(session)
                        .param("q", "ZZZ-NO-SUCH-MEMBER-999"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No members found")));
    }

    @Test
    @DisplayName("AC-a: Registration form displays format hints and successful POST creates member who can log in")
    void registerMemberPrgFlowAndLoginWithAssignedDemoPassword() throws Exception {
        MockHttpSession librarian = loginAsLibrarian();

        mockMvc.perform(get("/admin/members/new").session(librarian))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SYN-STU-")))
                .andExpect(content().string(containsString("synthetic.lms.local")))
                .andExpect(content().string(containsString("StudentPass2025!")));

        mockMvc.perform(post("/admin/members").session(librarian).with(csrf())
                        .param("memberId", "SYN-STU-0950")
                        .param("firstName", "Kerem")
                        .param("lastName", "Özkan")
                        .param("email", "syn-stu-0950@synthetic.lms.local")
                        .param("memberType", "STUDENT")
                        .param("department", "Computer Engineering"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/members"))
                .andExpect(flash().attributeExists("flashSuccess"));

        mockMvc.perform(get("/admin/members").session(librarian)
                        .flashAttr("flashSuccess", "Member SYN-STU-0950 registered as ACTIVE. Assigned synthetic demo password: StudentPass2025!"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("alert-success")))
                .andExpect(content().string(containsString("StudentPass2025!")));

        mockMvc.perform(post("/login").with(csrf())
                        .param("username", "SYN-STU-0950")
                        .param("password", "StudentPass2025!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/me/account"))
                .andExpect(authenticated().withUsername("SYN-STU-0950").withRoles("MEMBER"));
    }

    @Test
    @DisplayName("AC-b & ACT-S2-06: Invalid registrations return 200 inline errors (never 500)")
    void invalidRegistrationReturnsInlineErrors() throws Exception {
        MockHttpSession librarian = loginAsLibrarian();

        mockMvc.perform(post("/admin/members").session(librarian).with(csrf())
                        .param("memberId", "SYN-STU-0001")
                        .param("firstName", "Dup")
                        .param("lastName", "User")
                        .param("email", "dup951@synthetic.lms.local")
                        .param("memberType", "STUDENT")
                        .param("department", "Physics"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("already exists")));

        mockMvc.perform(post("/admin/members").session(librarian).with(csrf())
                        .param("memberId", "SYN-STU-0952")
                        .param("firstName", "Bad")
                        .param("lastName", "Email")
                        .param("email", "bad@gmail.com")
                        .param("memberType", "STUDENT")
                        .param("department", "Physics"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("synthetic.lms.local")));

        mockMvc.perform(post("/admin/members").session(librarian).with(csrf())
                        .param("memberId", "SYN-STU-0953")
                        .param("firstName", "A".repeat(101))
                        .param("lastName", "TooLong")
                        .param("email", "long953@synthetic.lms.local")
                        .param("memberType", "STUDENT")
                        .param("department", "Physics"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("100 characters")));

        mockMvc.perform(post("/admin/members").session(librarian).with(csrf())
                        .param("memberId", "SYN-STF-0954")
                        .param("firstName", "Wrong")
                        .param("lastName", "Type")
                        .param("email", "wrong954@synthetic.lms.local")
                        .param("memberType", "STUDENT")
                        .param("department", "Physics"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("prefix")));
    }

    @Test
    @DisplayName("AC-c & AC-d: Edit keeps memberId readonly and suspend/reactivate use CSRF + PRG")
    void editSuspendAndReactivateFlows() throws Exception {
        MockHttpSession librarian = loginAsLibrarian();
        Member member = memberRepository.findByMemberId("SYN-STU-0001").orElseThrow();

        mockMvc.perform(get("/admin/members/" + member.getId() + "/edit").session(librarian))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("readonly")))
                .andExpect(content().string(containsString("SYN-STU-0001")));

        mockMvc.perform(post("/admin/members/" + member.getId()).session(librarian).with(csrf())
                        .param("memberId", "SYN-ADM-9999")
                        .param("firstName", member.getFirstName())
                        .param("lastName", member.getLastName())
                        .param("email", member.getEmail())
                        .param("memberType", member.getMemberType().name())
                        .param("department", "Software Engineering"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/members"));

        Member updated = memberRepository.findById(member.getId()).orElseThrow();
        assertThat(updated.getMemberId()).isEqualTo("SYN-STU-0001");
        assertThat(updated.getDepartment()).isEqualTo("Software Engineering");

        mockMvc.perform(post("/admin/members/" + member.getId() + "/suspend").session(librarian).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("flashSuccess"));
        assertThat(memberRepository.findById(member.getId()).orElseThrow().getStatus()).isEqualTo(MemberStatus.SUSPENDED);

        mockMvc.perform(post("/admin/members/" + member.getId() + "/reactivate").session(librarian).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("flashSuccess"));
        assertThat(memberRepository.findById(member.getId()).orElseThrow().getStatus()).isEqualTo(MemberStatus.ACTIVE);

        mockMvc.perform(post("/admin/members/" + member.getId() + "/suspend").session(librarian))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("REV-S2-001: Edit form disables memberType select with hidden fallback while create form remains editable")
    void revS2001EditFormLocksMemberTypeWithHiddenInputAndCreateRemainsEditable() throws Exception {
        MockHttpSession librarian = loginAsLibrarian();
        Member member = memberRepository.findByMemberId("SYN-STU-0001").orElseThrow();

        String editHtml = mockMvc.perform(get("/admin/members/" + member.getId() + "/edit").session(librarian))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(editHtml).containsPattern("<select[^>]*id=\"memberType\"[^>]*disabled");
        assertThat(editHtml).contains("<input type=\"hidden\" name=\"memberType\" value=\"STUDENT\"/>");

        String createHtml = mockMvc.perform(get("/admin/members/new").session(librarian))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(createHtml).contains("<select id=\"memberType\"");
        assertThat(createHtml).doesNotContainPattern("<select[^>]*id=\"memberType\"[^>]*disabled");
    }

    @Test
    @DisplayName("REV-S2-001: POST /admin/members/{id} with tampered memberType returns 200 field error and preserves type")
    void revS2001PostUpdateWithTamperedMemberTypeReturns200FieldErrorAndPreservesType() throws Exception {
        MockHttpSession librarian = loginAsLibrarian();
        Member member = memberRepository.findByMemberId("SYN-STU-0001").orElseThrow();

        String html = mockMvc.perform(post("/admin/members/" + member.getId()).session(librarian).with(csrf())
                        .param("memberId", member.getMemberId())
                        .param("firstName", member.getFirstName())
                        .param("lastName", member.getLastName())
                        .param("email", member.getEmail())
                        .param("memberType", "ACADEMIC_STAFF")
                        .param("department", "Physics"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/member-form"))
                .andExpect(model().attributeHasFieldErrors("memberForm", "memberType"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Member reloaded = memberRepository.findById(member.getId()).orElseThrow();
        assertThat(reloaded.getMemberType()).isEqualTo(MemberType.STUDENT);
        assertThat(reloaded.getDepartment()).isEqualTo(member.getDepartment());
        assertThat(html).contains("<input type=\"hidden\" name=\"memberType\" value=\"STUDENT\"/>");
    }

    @Test
    @DisplayName("REV-S2-003: GET /admin/members ignores invalid enum filters and clamps out-of-range page bounds")
    @SuppressWarnings("unchecked")
    void revS2003ListMembersIgnoresInvalidEnumParamsAndClampsOutOfRangePage() throws Exception {
        MockHttpSession librarian = loginAsLibrarian();

        MvcResult invalidFilterResult = mockMvc.perform(get("/admin/members").session(librarian)
                        .param("type", "BOGUS")
                        .param("status", "NOPE"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/member-list"))
                .andExpect(model().attribute("selectedType", nullValue()))
                .andExpect(model().attribute("selectedStatus", nullValue()))
                .andExpect(content().string(containsString("SYN-STF-0010")))
                .andReturn();
        Page<Member> unfilteredPage = (Page<Member>) invalidFilterResult.getModelAndView().getModel().get("membersPage");
        assertThat(unfilteredPage.getTotalElements()).isEqualTo(60L);

        MvcResult highPageResult = mockMvc.perform(get("/admin/members").session(librarian)
                        .param("page", "9999")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/member-list"))
                .andExpect(content().string(not(containsString("Page 10000 /"))))
                .andReturn();

        Page<Member> clampedPage = (Page<Member>) highPageResult.getModelAndView().getModel().get("membersPage");
        assertThat(clampedPage.getTotalPages()).isGreaterThan(0);
        assertThat(clampedPage.getNumber()).isEqualTo(clampedPage.getTotalPages() - 1);
        assertThat(clampedPage.getNumberOfElements()).isGreaterThan(0);
        int start = clampedPage.getNumber() * clampedPage.getSize() + 1;
        int end = clampedPage.getNumber() * clampedPage.getSize() + clampedPage.getNumberOfElements();
        assertThat(start).isLessThanOrEqualTo(end);

        MvcResult negPageResult = mockMvc.perform(get("/admin/members").session(librarian)
                        .param("page", "-1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/member-list"))
                .andReturn();

        Page<Member> firstPage = (Page<Member>) negPageResult.getModelAndView().getModel().get("membersPage");
        assertThat(firstPage.getNumber()).isEqualTo(0);
    }
}
