/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies LMS-002 AC-1 exact row counts and status breakdowns against data/seed/*.json.
 */
package edu.adu.lms.seed;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "spring.datasource.url=jdbc:h2:mem:lms_seed_counts;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class SeedDataLoaderCountsTest {

    private static final Path SEED_DIR = Path.of("data/seed");

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LibrarianRepository librarianRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private FineRepository fineRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private JsonNode readSeedArray(String fileName) throws IOException {
        return objectMapper.readTree(SEED_DIR.resolve(fileName).toFile());
    }

    private long countFieldEquals(JsonNode array, String field, String expectedValue) {
        return StreamSupport.stream(array.spliterator(), false)
                .filter(node -> expectedValue.equals(node.get(field).asText()))
                .count();
    }

    @Test
    @DisplayName("AC-1: Loads exact Seed v2 row counts and status breakdowns verified against JSON files")
    void loadsExactSeedV2CountsAndBreakdowns() throws IOException {
        JsonNode booksJson = readSeedArray("books-openlibrary.json");
        JsonNode copiesJson = readSeedArray("copies.json");
        JsonNode membersJson = readSeedArray("members.json");
        JsonNode librariansJson = readSeedArray("librarians.json");
        JsonNode loansJson = readSeedArray("loans.json");
        JsonNode finesJson = readSeedArray("fines.json");
        JsonNode reservationsJson = readSeedArray("reservations.json");

        assertThat(bookRepository.count()).isEqualTo(booksJson.size()).isEqualTo(782L);
        long jsonReferenceOnly = StreamSupport.stream(booksJson.spliterator(), false)
                .filter(node -> node.get("referenceOnly").asBoolean())
                .count();
        assertThat(bookRepository.findByReferenceOnly(true)).hasSize((int) jsonReferenceOnly).hasSize(3);
        assertThat(bookRepository.findByReferenceOnly(false)).hasSize(779);

        assertThat(bookCopyRepository.count()).isEqualTo(copiesJson.size()).isEqualTo(1706L);
        assertThat(bookCopyRepository.countByStatus(BookCopyStatus.AVAILABLE))
                .isEqualTo(countFieldEquals(copiesJson, "status", "AVAILABLE")).isEqualTo(1624L);
        assertThat(bookCopyRepository.countByStatus(BookCopyStatus.LOANED))
                .isEqualTo(countFieldEquals(copiesJson, "status", "LOANED")).isEqualTo(59L);
        assertThat(bookCopyRepository.countByStatus(BookCopyStatus.MAINTENANCE))
                .isEqualTo(countFieldEquals(copiesJson, "status", "MAINTENANCE")).isEqualTo(15L);
        assertThat(bookCopyRepository.countByStatus(BookCopyStatus.LOST))
                .isEqualTo(countFieldEquals(copiesJson, "status", "LOST")).isEqualTo(5L);
        assertThat(bookCopyRepository.countByStatus(BookCopyStatus.RESERVED))
                .isEqualTo(countFieldEquals(copiesJson, "status", "RESERVED")).isEqualTo(3L);

        assertThat(memberRepository.count()).isEqualTo(membersJson.size()).isEqualTo(60L);
        assertThat(memberRepository.findByMemberType(MemberType.STUDENT))
                .hasSize((int) countFieldEquals(membersJson, "memberType", "STUDENT")).hasSize(40);
        assertThat(memberRepository.findByMemberType(MemberType.ACADEMIC_STAFF))
                .hasSize((int) countFieldEquals(membersJson, "memberType", "ACADEMIC_STAFF")).hasSize(10);
        assertThat(memberRepository.findByMemberType(MemberType.ADMINISTRATIVE_STAFF))
                .hasSize((int) countFieldEquals(membersJson, "memberType", "ADMINISTRATIVE_STAFF")).hasSize(10);
        assertThat(memberRepository.findByStatus(MemberStatus.ACTIVE))
                .hasSize((int) countFieldEquals(membersJson, "status", "ACTIVE")).hasSize(55);
        assertThat(memberRepository.findByStatus(MemberStatus.SUSPENDED))
                .hasSize((int) countFieldEquals(membersJson, "status", "SUSPENDED")).hasSize(5);

        assertThat(librarianRepository.count()).isEqualTo(librariansJson.size()).isEqualTo(3L);

        assertThat(loanRepository.count()).isEqualTo(loansJson.size()).isEqualTo(164L);
        assertThat(loanRepository.findByStatus(LoanStatus.ACTIVE))
                .hasSize((int) countFieldEquals(loansJson, "status", "ACTIVE")).hasSize(59);
        assertThat(loanRepository.findByStatus(LoanStatus.RETURNED))
                .hasSize((int) countFieldEquals(loansJson, "status", "RETURNED")).hasSize(100);
        assertThat(loanRepository.findByStatus(LoanStatus.LOST))
                .hasSize((int) countFieldEquals(loansJson, "status", "LOST")).hasSize(5);

        assertThat(fineRepository.count()).isEqualTo(finesJson.size()).isEqualTo(47L);
        var unpaidFines = fineRepository.findByStatus(FineStatus.UNPAID);
        assertThat(unpaidFines).hasSize((int) countFieldEquals(finesJson, "status", "UNPAID")).hasSize(26);
        BigDecimal unpaidTotal = unpaidFines.stream()
                .map(Fine::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(unpaidTotal).isEqualByComparingTo(new BigDecimal("187.50"));
        assertThat(fineRepository.findByStatus(FineStatus.PAID))
                .hasSize((int) countFieldEquals(finesJson, "status", "PAID")).hasSize(16);
        assertThat(fineRepository.findByStatus(FineStatus.WAIVED))
                .hasSize((int) countFieldEquals(finesJson, "status", "WAIVED")).hasSize(5);

        assertThat(reservationRepository.count()).isEqualTo(reservationsJson.size()).isEqualTo(22L);
        assertThat(reservationRepository.findByStatus(ReservationStatus.WAITING))
                .hasSize((int) countFieldEquals(reservationsJson, "status", "WAITING")).hasSize(19);
        assertThat(reservationRepository.findByStatus(ReservationStatus.READY))
                .hasSize((int) countFieldEquals(reservationsJson, "status", "READY")).hasSize(3);
    }
}
