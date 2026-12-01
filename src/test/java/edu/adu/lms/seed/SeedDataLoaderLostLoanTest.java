/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies LMS-002 AC-4 LOST loan handling (null returnDate, shifted lostReportedOn, LOST copy state).
 */
package edu.adu.lms.seed;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "spring.datasource.url=jdbc:h2:mem:lms_seed_lost;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class SeedDataLoaderLostLoanTest {

    private static final LocalDate FIXED_TODAY = LocalDate.of(2026, 12, 1);
    private static final long EXPECTED_DELTA_DAYS = 40L;
    private static final Path SEED_DIR = Path.of("data/seed");

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(FIXED_TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        }
    }

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private FineRepository fineRepository;

    @Test
    @Transactional(readOnly = true)
    @DisplayName("AC-4: Preserves null returnDate and shifts lostReportedOn on all LOST loans")
    void lostLoansKeepNullReturnDateAndShiftLostReportedOn() throws IOException {
        JsonNode loansJson = objectMapper.readTree(SEED_DIR.resolve("loans.json").toFile());
        Map<String, LocalDate> expectedLostDates = StreamSupport.stream(loansJson.spliterator(), false)
                .filter(node -> "LOST".equals(node.get("status").asText()))
                .collect(Collectors.toMap(
                        node -> node.get("loanId").asText(),
                        node -> LocalDate.parse(node.get("lostReportedOn").asText()).plusDays(EXPECTED_DELTA_DAYS)
                ));

        List<Loan> lostLoans = loanRepository.findByStatus(LoanStatus.LOST);
        assertThat(lostLoans).hasSize(5).hasSize(expectedLostDates.size());

        for (Loan lostLoan : lostLoans) {
            assertThat(lostLoan.getReturnDate()).isNull();
            assertThat(lostLoan.getLostReportedOn()).isEqualTo(expectedLostDates.get(lostLoan.getLoanId()));
            assertThat(lostLoan.getActiveCopyBarcode()).isNull();
            assertThat(lostLoan.getAppraisedValue()).isNull();
            assertThat(lostLoan.getBookCopy().getStatus()).isEqualTo(BookCopyStatus.LOST);

            Fine fine = fineRepository.findByLoanLoanId(lostLoan.getLoanId()).orElseThrow();
            assertThat(fine.getAssessedOn()).isEqualTo(lostLoan.getLostReportedOn());
        }
    }
}
