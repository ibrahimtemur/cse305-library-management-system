/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc controller tests for /desk/fines/{fineId}/settle, pay, waive, and safeReturnTo validation (LMS-011).
 */
package edu.adu.lms.web;

import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.repository.FineRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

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
        "spring.datasource.url=jdbc:h2:mem:lms_fine_settle_web_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class FineSettlementControllerTest {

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

    private Fine findClosedUnpaidFine() {
        return fineRepository.findAllWithDetails().stream()
                .filter(f -> f.getStatus() == FineStatus.UNPAID && f.getLoan().getStatus() != LoanStatus.ACTIVE)
                .findFirst()
                .orElseThrow();
    }

    private Fine findActiveUnpaidFine() {
        return fineRepository.findAllWithDetails().stream()
                .filter(f -> f.getStatus() == FineStatus.UNPAID && f.getLoan().getStatus() == LoanStatus.ACTIVE)
                .findFirst()
                .orElseThrow();
    }

    @Test
    @DisplayName("GET /desk/fines/{id}/settle renders settlement confirmation page with pay/waive forms")
    void getSettleRendersFineDetails() throws Exception {
        MockHttpSession session = librarianSession();
        Fine fine = findClosedUnpaidFine();

        mockMvc.perform(get("/desk/fines/{fineId}/settle", fine.getFineId()).session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/fine-settle"))
                .andExpect(model().attribute("activeNav", "fines"))
                .andExpect(content().string(containsString(fine.getFineId())))
                .andExpect(content().string(containsString("/pay")))
                .andExpect(content().string(containsString("/waive")));
    }

    @Test
    @DisplayName("POST /desk/fines/{id}/pay settles closed-loan fine as PAID and respects safeReturnTo")
    void postPayMarksPaidAndSanitizesReturnTo() throws Exception {
        MockHttpSession session = librarianSession();
        Fine fine = findClosedUnpaidFine();

        mockMvc.perform(post("/desk/fines/{fineId}/pay", fine.getFineId())
                        .session(session)
                        .with(csrf())
                        .param("returnTo", "https://evil.test/steal"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/desk/fines"))
                .andExpect(flash().attributeExists("flashSuccess"));

        Fine updated = fineRepository.findByFineId(fine.getFineId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(FineStatus.PAID);
        assertThat(updated.getSettledOn()).isNotNull();
    }

    @Test
    @DisplayName("POST /desk/fines/{id}/waive settles closed-loan fine as WAIVED and allows /admin/reports/overdue returnTo")
    void postWaiveMarksWaivedAndAllowsSafeInternalReturnTo() throws Exception {
        MockHttpSession session = librarianSession();
        List<Fine> closedUnpaid = fineRepository.findAllWithDetails().stream()
                .filter(f -> f.getStatus() == FineStatus.UNPAID && f.getLoan().getStatus() != LoanStatus.ACTIVE)
                .toList();
        Fine fine = closedUnpaid.get(0);

        mockMvc.perform(post("/desk/fines/{fineId}/waive", fine.getFineId())
                        .session(session)
                        .with(csrf())
                        .param("returnTo", "/admin/reports/overdue"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/reports/overdue"))
                .andExpect(flash().attributeExists("flashSuccess"));

        Fine updated = fineRepository.findByFineId(fine.getFineId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(FineStatus.WAIVED);
    }

    @Test
    @DisplayName("POST /desk/fines/{id}/pay rejects ACTIVE loan fine with flashError and keeps status UNPAID")
    void postPayOnActiveLoanRejected() throws Exception {
        MockHttpSession session = librarianSession();
        Fine activeFine = findActiveUnpaidFine();

        mockMvc.perform(post("/desk/fines/{fineId}/pay", activeFine.getFineId())
                        .session(session)
                        .with(csrf())
                        .param("returnTo", "//evil.test/phish"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/desk/fines/" + activeFine.getFineId() + "/settle"))
                .andExpect(flash().attributeExists("flashError"));

        assertThat(fineRepository.findByFineId(activeFine.getFineId()).orElseThrow().getStatus())
                .isEqualTo(FineStatus.UNPAID);
    }
}
