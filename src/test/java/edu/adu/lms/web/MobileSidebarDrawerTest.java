/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies offline mobile sidebar drawer markup, static JS asset, and role scoping (T-006-6, ACT-S2-02).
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
        "spring.datasource.url=jdbc:h2:mem:lms_member_web_shared;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class MobileSidebarDrawerTest {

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
    @DisplayName("T-006-6: ROLE_LIBRARIAN renders drawer toggle, sidebar ID, backdrop, and local sidebar.js without external URLs")
    void librarianRendersMobileDrawerAndLocalScript() throws Exception {
        MockHttpSession librarian = login("syn-lib-0001", "StaffPass2025!");

        mockMvc.perform(get("/admin/members").session(librarian))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"sidebar-toggle\"")))
                .andExpect(content().string(containsString("id=\"librarian-sidebar\"")))
                .andExpect(content().string(containsString("id=\"sidebar-backdrop\"")))
                .andExpect(content().string(containsString("/js/sidebar.js")));

        mockMvc.perform(get("/js/sidebar.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("http://"))))
                .andExpect(content().string(not(containsString("https://"))));
    }

    @Test
    @DisplayName("T-006-6: ROLE_MEMBER does not render librarian drawer toggle or sidebar script")
    void memberDoesNotRenderLibrarianDrawer() throws Exception {
        MockHttpSession member = login("SYN-STU-0001", "StudentPass2025!");

        mockMvc.perform(get("/me/account").session(member))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("id=\"sidebar-toggle\""))))
                .andExpect(content().string(not(containsString("id=\"librarian-sidebar\""))))
                .andExpect(content().string(not(containsString("/js/sidebar.js"))));
    }
}
