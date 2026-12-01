/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies LMS-002 AC-2 date shifting across all entities and preservation of overdue/due-soon counts.
 */
package edu.adu.lms.seed;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "spring.datasource.url=jdbc:h2:mem:lms_seed_shift;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class SeedDataLoaderDateShiftTest {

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
    private BookRepository bookRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private FineRepository fineRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private static LocalDate shiftedOrNull(JsonNode node, String field) {
        JsonNode val = node.get(field);
        if (val == null || val.isNull()) {
            return null;
        }
        return LocalDate.parse(val.asText()).plusDays(EXPECTED_DELTA_DAYS);
    }

    @Test
    @DisplayName("AC-2: Shifts all member, loan, fine, and reservation dates by delta = today - REFERENCE_DATE")
    void shiftsAllOperationalDatesConsistentlyAndLeavesPublishYearUntouched() throws IOException {
        JsonNode booksJson = objectMapper.readTree(SEED_DIR.resolve("books-openlibrary.json").toFile());
        Map<String, Book> booksByIsbn = bookRepository.findAll().stream()
                .collect(Collectors.toMap(Book::getIsbn13, Function.identity()));
        for (JsonNode b : booksJson) {
            Book entity = booksByIsbn.get(b.get("isbn13").asText());
            Integer expectedYear = b.get("firstPublishYear").isNull() ? null : b.get("firstPublishYear").asInt();
            assertThat(entity.getFirstPublishYear()).isEqualTo(expectedYear);
        }

        JsonNode membersJson = objectMapper.readTree(SEED_DIR.resolve("members.json").toFile());
        Map<String, Member> membersById = memberRepository.findAll().stream()
                .collect(Collectors.toMap(Member::getMemberId, Function.identity()));
        for (JsonNode m : membersJson) {
            Member entity = membersById.get(m.get("memberId").asText());
            assertThat(entity.getRegisteredOn()).isEqualTo(shiftedOrNull(m, "registeredOn"));
        }

        JsonNode loansJson = objectMapper.readTree(SEED_DIR.resolve("loans.json").toFile());
        Map<String, Loan> loansById = loanRepository.findAll().stream()
                .collect(Collectors.toMap(Loan::getLoanId, Function.identity()));
        for (JsonNode l : loansJson) {
            Loan entity = loansById.get(l.get("loanId").asText());
            assertThat(entity.getCheckoutDate()).isEqualTo(shiftedOrNull(l, "checkoutDate"));
            assertThat(entity.getDueDate()).isEqualTo(shiftedOrNull(l, "dueDate"));
            assertThat(entity.getReturnDate()).isEqualTo(shiftedOrNull(l, "returnDate"));
            assertThat(entity.getRenewedOn()).isEqualTo(shiftedOrNull(l, "renewedOn"));
            assertThat(entity.getLostReportedOn()).isEqualTo(shiftedOrNull(l, "lostReportedOn"));
        }

        JsonNode finesJson = objectMapper.readTree(SEED_DIR.resolve("fines.json").toFile());
        Map<String, Fine> finesById = fineRepository.findAll().stream()
                .collect(Collectors.toMap(Fine::getFineId, Function.identity()));
        for (JsonNode f : finesJson) {
            Fine entity = finesById.get(f.get("fineId").asText());
            assertThat(entity.getAssessedOn()).isEqualTo(shiftedOrNull(f, "assessedOn"));
            assertThat(entity.getSettledOn()).isEqualTo(shiftedOrNull(f, "settledOn"));
        }

        JsonNode reservationsJson = objectMapper.readTree(SEED_DIR.resolve("reservations.json").toFile());
        Map<String, Reservation> reservationsById = reservationRepository.findAll().stream()
                .collect(Collectors.toMap(Reservation::getReservationId, Function.identity()));
        for (JsonNode r : reservationsJson) {
            Reservation entity = reservationsById.get(r.get("reservationId").asText());
            assertThat(entity.getCreatedOn()).isEqualTo(shiftedOrNull(r, "createdOn"));
            assertThat(entity.getReadyOn()).isEqualTo(shiftedOrNull(r, "readyOn"));
            assertThat(entity.getHoldUntil()).isEqualTo(shiftedOrNull(r, "holdUntil"));
            if (entity.getStatus() == ReservationStatus.READY) {
                assertThat(entity.getHoldUntil()).isEqualTo(entity.getReadyOn().plusDays(3));
            }
        }
    }

    @Test
    @DisplayName("AC-2: Preserves active overdue (15), due-soon (12), and on-time (32) counts and overdue day counts on runtime date")
    void preservesOverdueDueSoonOnTimeCountsAndOverdueDays() {
        List<Loan> activeLoans = loanRepository.findByStatus(LoanStatus.ACTIVE);
        assertThat(activeLoans).hasSize(59);

        List<Loan> overdueLoans = activeLoans.stream()
                .filter(l -> l.getDueDate().isBefore(FIXED_TODAY))
                .toList();
        long dueSoonCount = activeLoans.stream()
                .filter(l -> !l.getDueDate().isBefore(FIXED_TODAY) && !l.getDueDate().isAfter(FIXED_TODAY.plusDays(3)))
                .count();
        long onTimeCount = activeLoans.stream()
                .filter(l -> l.getDueDate().isAfter(FIXED_TODAY.plusDays(3)))
                .count();

        assertThat(overdueLoans).hasSize(15);
        assertThat(dueSoonCount).isEqualTo(12L);
        assertThat(onTimeCount).isEqualTo(32L);

        for (Loan overdueLoan : overdueLoans) {
            Fine fine = fineRepository.findByLoanLoanId(overdueLoan.getLoanId())
                    .orElseThrow(() -> new AssertionError("Missing fine for active overdue loan " + overdueLoan.getLoanId()));
            long runtimeOverdueDays = ChronoUnit.DAYS.between(overdueLoan.getDueDate(), FIXED_TODAY);
            assertThat(runtimeOverdueDays).isEqualTo(fine.getOverdueDays().longValue());
        }
    }
}
