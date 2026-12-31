/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc controller and template hygiene tests for /admin/dashboard (LMS-015) and /admin/reports/overdue (LMS-021).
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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "lms.reservation.scheduling.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_dash_report_web_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class DashboardAndReportControllerTest {

    private static final Pattern EXTERNAL_URL = Pattern.compile("(href|src|@import)\\s*[=(\"']+\\s*https?://", Pattern.CASE_INSENSITIVE);
    private static final Pattern SAME_TAG_IF_REPLACE = Pattern.compile("<[^>]*\\bth:if\\s*=[^>]*\\bth:replace\\s*=|<[^>]*\\bth:replace\\s*=[^>]*\\bth:if\\s*=", Pattern.DOTALL);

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
    @DisplayName("GET /admin/dashboard renders KPI summary cards with librarian username and exact Seed v2 counts")
    void dashboardRendersKpis() throws Exception {
        MockHttpSession session = login("syn-lib-0001", "StaffPass2025!");

        mockMvc.perform(get("/admin/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attribute("activeNav", "dashboard"))
                .andExpect(content().string(containsString("syn-lib-0001")))
                .andExpect(content().string(containsString("782")))
                .andExpect(content().string(containsString("1,706")))
                .andExpect(content().string(containsString("187.50")))
                .andExpect(content().string(containsString("59")))
                .andExpect(content().string(containsString("15")))
                .andExpect(content().string(containsString("12")))
                .andExpect(content().string(containsString("32")));
    }

    @Test
    @DisplayName("GET /admin/reports/overdue renders overdue active loans and UNPAID fines matching KPIs")
    void overdueReportRendersTables() throws Exception {
        MockHttpSession session = login("syn-lib-0001", "StaffPass2025!");

        mockMvc.perform(get("/admin/reports/overdue").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/overdue-report"))
                .andExpect(model().attribute("activeNav", "reports"))
                .andExpect(content().string(containsString("187.50")))
                .andExpect(content().string(containsString("26")))
                .andExpect(content().string(containsString("15")))
                .andExpect(content().string(containsString("FINE-0047")));
    }

    @Test
    @DisplayName("RBAC: Guests redirect to /login and ROLE_MEMBER gets 403 on dashboard and overdue report")
    void rbacEnforced() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/admin/reports/overdue"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        MockHttpSession memberSession = login("SYN-STU-0001", "StudentPass2025!");
        mockMvc.perform(get("/admin/dashboard").session(memberSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/reports/overdue").session(memberSession))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Templates admin/dashboard.html and admin/overdue-report.html satisfy headers, NFR-004, and Thymeleaf rules")
    void templateHygieneVerified() throws IOException {
        for (Path p : List.of(
                Path.of("src/main/resources/templates/admin/dashboard.html"),
                Path.of("src/main/resources/templates/admin/overdue-report.html"))) {
            assertThat(p).exists();
            String html = Files.readString(p, StandardCharsets.UTF_8);
            assertThat(html)
                    .contains("Ibrahim Temur, Omer Faruk Kuş")
                    .contains("231805033, 231805026")
                    .contains("General Comments:");
            assertThat(EXTERNAL_URL.matcher(html).find()).isFalse();
            assertThat(SAME_TAG_IF_REPLACE.matcher(html).find()).isFalse();
        }
        assertThat(Path.of("src/main/resources/templates/admin/dashboard-placeholder.html")).doesNotExist();
    }
}
