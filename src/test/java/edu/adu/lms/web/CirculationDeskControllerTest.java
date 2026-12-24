/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc controller tests for /desk/checkout preview, PRG checkout, validation, and rule enforcement (LMS-007).
 */
package edu.adu.lms.web;

import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.LoanRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Clock;
import java.time.LocalDate;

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
        "spring.datasource.url=jdbc:h2:mem:lms_checkout_web_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class CirculationDeskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private Clock clock;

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
    @DisplayName("GET /desk/checkout renders offline form with active sidebar link and BR-016 reminder")
    void getDeskCheckoutRendersForm() throws Exception {
        MockHttpSession session = librarianSession();

        mockMvc.perform(get("/desk/checkout").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/checkout"))
                .andExpect(model().attribute("activeNav", "checkout"))
                .andExpect(content().string(containsString("BR-016")))
                .andExpect(content().string(containsString("Desk Checkout")));
    }

    @Test
    @DisplayName("GET /desk/checkout with memberId and barcode renders read-only eligibility preview without persisting")
    void getPreviewShowsEligibilityWithoutCreatingLoan() throws Exception {
        MockHttpSession session = librarianSession();
        long beforeLoans = loanRepository.count();
        LocalDate expectedDue = LocalDate.now(clock).plusDays(30);

        mockMvc.perform(get("/desk/checkout")
                        .session(session)
                        .param("memberId", "SYN-STU-0003")
                        .param("barcode", "LMS-COPY-1001"))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/checkout"))
                .andExpect(model().attributeExists("preview"))
                .andExpect(content().string(containsString("SYN-STU-0003")))
                .andExpect(content().string(containsString("LMS-COPY-1001")))
                .andExpect(content().string(containsString(expectedDue.toString())));

        assertThat(loanRepository.count()).isEqualTo(beforeLoans);
    }

    @Test
    @DisplayName("GET /desk/checkout preview reports SUSPENDED and referenceOnly violations together")
    void getPreviewShowsMultipleViolations() throws Exception {
        MockHttpSession session = librarianSession();

        mockMvc.perform(get("/desk/checkout")
                        .session(session)
                        .param("memberId", "SYN-STU-0018")
                        .param("barcode", "LMS-COPY-2010"))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/checkout"))
                .andExpect(content().string(containsString("SUSPENDED")))
                .andExpect(content().string(containsString("reference work, not for loan")));
    }

    @Test
    @DisplayName("POST /desk/checkout valid request creates loan, sets copy LOANED, and redirects with flashSuccess")
    void postValidCheckoutRedirectsWithFlashSuccess() throws Exception {
        MockHttpSession session = librarianSession();
        long beforeLoans = loanRepository.count();
        LocalDate expectedDue = LocalDate.now(clock).plusDays(30);

        mockMvc.perform(post("/desk/checkout")
                        .session(session)
                        .with(csrf())
                        .param("memberId", "SYN-STU-0007")
                        .param("barcode", "LMS-COPY-1002"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/desk/checkout"))
                .andExpect(flash().attribute("flashSuccess", containsString("LOAN-")))
                .andExpect(flash().attribute("flashSuccess", containsString(expectedDue.toString())));

        assertThat(loanRepository.count()).isEqualTo(beforeLoans + 1);
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-1002").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.LOANED);
    }

    @Test
    @DisplayName("POST /desk/checkout with blank inputs returns 200 with validation error and zero HTTP 500")
    void postBlankInputsReturns200() throws Exception {
        MockHttpSession session = librarianSession();

        mockMvc.perform(post("/desk/checkout")
                        .session(session)
                        .with(csrf())
                        .param("memberId", "")
                        .param("barcode", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/checkout"))
                .andExpect(model().attributeHasFieldErrors("checkoutForm", "memberId", "barcode"));
    }

    @Test
    @DisplayName("POST /desk/checkout directly for ineligible request re-evaluates server-side and returns 200 with violations")
    void postIneligibleDirectRequestReturns200WithFlashError() throws Exception {
        MockHttpSession session = librarianSession();
        long beforeLoans = loanRepository.count();

        mockMvc.perform(post("/desk/checkout")
                        .session(session)
                        .with(csrf())
                        .param("memberId", "SYN-STU-0018")
                        .param("barcode", "LMS-COPY-2010"))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/checkout"))
                .andExpect(model().attributeExists("flashError", "violations"))
                .andExpect(content().string(containsString("SUSPENDED")))
                .andExpect(content().string(containsString("reference work, not for loan")));

        assertThat(loanRepository.count()).isEqualTo(beforeLoans);
    }

    @Test
    @DisplayName("REV-S2-006: Barcode-only / unknown-member preview shows neutral Pending member lookup badge for cooldown")
    void revS2006BarcodeOnlyPreviewShowsPendingMemberLookupForCooldown() throws Exception {
        MockHttpSession session = librarianSession();

        String html = mockMvc.perform(get("/desk/checkout")
                        .session(session)
                        .param("memberId", "SYN-XXX-9999")
                        .param("barcode", "LMS-COPY-1001"))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/checkout"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        int cooldownIdx = html.indexOf("30-Day Cooldown (BR-006)");
        assertThat(cooldownIdx).isGreaterThan(0);
        int rowEndIdx = html.indexOf("</li>", cooldownIdx);
        String cooldownRow = html.substring(cooldownIdx, rowEndIdx);
        assertThat(cooldownRow).contains("Pending member lookup");
        assertThat(cooldownRow).contains("badge-neutral");
        assertThat(cooldownRow).doesNotContain(">Pass<");
    }
}
