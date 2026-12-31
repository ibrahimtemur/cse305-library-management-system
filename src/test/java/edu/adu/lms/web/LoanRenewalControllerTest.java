/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: MockMvc controller tests for /me/loans/{loanId}/renew and /desk/loans/{loanId}/renew (LMS-014).
 */
package edu.adu.lms.web;

import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.ReservationRepository;
import edu.adu.lms.domain.enums.ReservationStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "lms.auth.demo.enabled=true",
        "lms.reservation.scheduling.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:lms_loan_renewal_web_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LoanRenewalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private ReservationRepository reservationRepository;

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
    @DisplayName("Member cannot renew another member's loan via POST /me/loans/{id}/renew (403 IDOR)")
    void memberIdorRenewalForbidden() throws Exception {
        Set<String> reservedIsbns = reservationRepository.findAllWithDetails().stream()
                .filter(r -> r.getStatus() == ReservationStatus.WAITING || r.getStatus() == ReservationStatus.READY)
                .map(r -> r.getBook().getIsbn13())
                .collect(Collectors.toSet());

        Loan otherMemberLoan = loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, LocalDate.now().plusYears(10)).stream()
                .filter(l -> !l.getMember().getMemberId().equals("SYN-STU-0001"))
                .filter(l -> l.getRenewalCount() == 0)
                .findFirst()
                .orElseThrow();

        MockHttpSession memberSession = login("SYN-STU-0001", "StudentPass2025!");

        mockMvc.perform(post("/me/loans/{loanId}/renew", otherMemberLoan.getLoanId())
                        .session(memberSession)
                        .with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(loanRepository.findByLoanId(otherMemberLoan.getLoanId()).orElseThrow().getRenewalCount()).isZero();
        assertThat(reservedIsbns).isNotNull();
    }

    @Test
    @DisplayName("Librarian POST /desk/loans/{id}/renew respects safeReturnTo and rejects invalid loan cleanly")
    void deskRenewValidatesReturnToAndHandlesRejection() throws Exception {
        MockHttpSession libSession = login("syn-lib-0001", "StaffPass2025!");

        mockMvc.perform(post("/desk/loans/{loanId}/renew", "LOAN-DOES-NOT-EXIST")
                        .session(libSession)
                        .with(csrf())
                        .param("returnTo", "https://evil.test/steal"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"))
                .andExpect(flash().attributeExists("flashError"));

        Loan overdue = loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, LocalDate.now()).get(0);
        mockMvc.perform(post("/desk/loans/{loanId}/renew", overdue.getLoanId())
                        .session(libSession)
                        .with(csrf())
                        .param("returnTo", "/admin/members/" + overdue.getMember().getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/members/" + overdue.getMember().getId()))
                .andExpect(flash().attributeExists("flashError"));

        assertThat(loanRepository.findByLoanId(overdue.getLoanId()).orElseThrow().getRenewalCount()).isZero();
    }
}
