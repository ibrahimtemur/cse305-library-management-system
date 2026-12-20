/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc controller tests for /desk/fines ledger, filters, invalid status handling, and idempotent sync (LMS-009).
 */
package edu.adu.lms.web;

import edu.adu.lms.repository.FineRepository;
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
        "spring.datasource.url=jdbc:h2:mem:lms_fines_web_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class FinesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FineRepository fineRepository;

    private MockHttpSession librarianSession() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "syn-lib-0001")
                        .param("password", "StaffPass2025!"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    @DisplayName("GET /desk/fines renders Seed v2 KPIs, policy rules, and LMS-011 note without mutating DB")
    void getFinesRendersLedgerAndKpis() throws Exception {
        MockHttpSession session = librarianSession();
        long beforeCount = fineRepository.count();

        mockMvc.perform(get("/desk/fines").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/overdue-fines"))
                .andExpect(model().attribute("activeNav", "fines"))
                .andExpect(model().attribute("selectedStatus", "ALL"))
                .andExpect(content().string(containsString("0.25 TRY")))
                .andExpect(content().string(containsString("187.50")))
                .andExpect(content().string(containsString("LMS-011")))
                .andExpect(content().string(containsString("FINE-0047")))
                .andExpect(content().string(containsString("15")))
                .andExpect(content().string(containsString("26")))
                .andExpect(content().string(containsString("47")));

        assertThat(fineRepository.count()).isEqualTo(beforeCount).isEqualTo(47);
    }

    @Test
    @DisplayName("GET /desk/fines supports UNPAID, PAID, WAIVED filters and safely falls back on bogus status")
    void statusFiltersWorkSafely() throws Exception {
        MockHttpSession session = librarianSession();

        mockMvc.perform(get("/desk/fines").param("status", "UNPAID").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedStatus", "UNPAID"))
                .andExpect(content().string(containsString("FINE-0047")));

        mockMvc.perform(get("/desk/fines").param("status", "paid").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedStatus", "PAID"));

        mockMvc.perform(get("/desk/fines").param("status", "WAIVED").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedStatus", "WAIVED"))
                .andExpect(content().string(containsString("FINE-0001")));

        mockMvc.perform(get("/desk/fines").param("status", "BOGUS").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedStatus", "ALL"))
                .andExpect(content().string(containsString("47")));
    }

    @Test
    @DisplayName("POST /desk/fines/sync with CSRF redirects with flashSuccess and stays idempotent")
    void postSyncIsIdempotentAndUsesPrg() throws Exception {
        MockHttpSession session = librarianSession();
        long beforeCount = fineRepository.count();

        mockMvc.perform(post("/desk/fines/sync")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/desk/fines"))
                .andExpect(flash().attributeExists("flashSuccess"));

        assertThat(fineRepository.count()).isEqualTo(beforeCount).isEqualTo(47);
    }
}
