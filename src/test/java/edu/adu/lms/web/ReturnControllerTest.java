/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc controller tests for /desk/return preview, PRG return confirmation, validation, and rejection handling (LMS-010).
 */
package edu.adu.lms.web;

import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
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
        "spring.datasource.url=jdbc:h2:mem:lms_return_web_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
class ReturnControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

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
    @DisplayName("GET /desk/return renders offline form with active sidebar link")
    void getDeskReturnRendersForm() throws Exception {
        MockHttpSession session = librarianSession();

        mockMvc.perform(get("/desk/return").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/return"))
                .andExpect(model().attribute("activeNav", "return"))
                .andExpect(content().string(containsString("Desk Return")));
    }

    @Test
    @DisplayName("GET /desk/return?barcode= shows read-only active loan preview without mutating DB")
    void getPreviewShowsActiveLoanWithoutPersisting() throws Exception {
        MockHttpSession session = librarianSession();

        mockMvc.perform(get("/desk/return").param("barcode", "LMS-COPY-1019").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/return"))
                .andExpect(content().string(containsString("LOAN-0093")))
                .andExpect(content().string(containsString("LMS-COPY-1019")))
                .andExpect(content().string(containsString("AVAILABLE")));

        assertThat(loanRepository.findByLoanId("LOAN-0093").orElseThrow().getStatus())
                .isEqualTo(LoanStatus.ACTIVE);
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-1019").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.LOANED);
    }

    @Test
    @DisplayName("GET /desk/return?barcode=UNKNOWN-999 returns 200 with inline rejection message")
    void getPreviewUnknownBarcodeReturns200() throws Exception {
        MockHttpSession session = librarianSession();

        mockMvc.perform(get("/desk/return").param("barcode", "UNKNOWN-999").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/return"))
                .andExpect(content().string(containsString("not found")));
    }

    @Test
    @DisplayName("POST /desk/return rejects blank, overlong, and already-AVAILABLE barcodes cleanly with flashError")
    void postInvalidAndAvailableBarcodesRejectedCleanly() throws Exception {
        MockHttpSession session = librarianSession();

        mockMvc.perform(post("/desk/return").session(session).with(csrf()).param("barcode", "   "))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/return"))
                .andExpect(model().attributeExists("flashError"));

        mockMvc.perform(post("/desk/return").session(session).with(csrf()).param("barcode", "A".repeat(33)))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/return"))
                .andExpect(model().attributeExists("flashError"));

        mockMvc.perform(post("/desk/return").session(session).with(csrf()).param("barcode", "LMS-COPY-1001"))
                .andExpect(status().isOk())
                .andExpect(view().name("desk/return"))
                .andExpect(model().attributeExists("flashError"))
                .andExpect(content().string(containsString("AVAILABLE")));
    }

    @Test
    @DisplayName("POST /desk/return for overdue seed loan LOAN-0090 uses PRG, sets AVAILABLE, and preserves single fine row")
    void postOverdueSeedLoanReturnRedirectsWithSingleFine() throws Exception {
        MockHttpSession session = librarianSession();
        long beforeFines = fineRepository.count();

        mockMvc.perform(post("/desk/return").session(session).with(csrf()).param("barcode", "LMS-COPY-1128"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/desk/return"))
                .andExpect(flash().attributeExists("flashSuccess"))
                .andExpect(flash().attributeExists("lastReceipt"));

        assertThat(loanRepository.findByLoanId("LOAN-0090").orElseThrow().getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-1128").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
        assertThat(fineRepository.count()).isEqualTo(beforeFines);
    }

    @Test
    @DisplayName("POST /desk/return for on-time seed loan LOAN-0116 uses PRG, sets AVAILABLE, and creates no fine")
    void postOnTimeSeedLoanReturnCreatesNoFine() throws Exception {
        MockHttpSession session = librarianSession();
        long beforeFines = fineRepository.count();

        mockMvc.perform(post("/desk/return").session(session).with(csrf()).param("barcode", "LMS-COPY-2505"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/desk/return"))
                .andExpect(flash().attributeExists("flashSuccess"))
                .andExpect(flash().attributeExists("lastReceipt"));

        assertThat(loanRepository.findByLoanId("LOAN-0116").orElseThrow().getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(bookCopyRepository.findByBarcode("LMS-COPY-2505").orElseThrow().getStatus())
                .isEqualTo(BookCopyStatus.AVAILABLE);
        assertThat(fineRepository.count()).isEqualTo(beforeFines);
    }
}
