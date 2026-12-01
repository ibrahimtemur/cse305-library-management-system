/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies lms.seed.enabled=false startup behavior, partial-DB idempotency, and atomic rollback on invalid seed references.
 */
package edu.adu.lms.seed;

import edu.adu.lms.domain.Librarian;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "lms.seed.enabled=false",
        "lms.seed.location=data/seed",
        "spring.datasource.url=jdbc:h2:mem:lms_seed_guard;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SeedDataLoaderGuardTest {

    @Autowired
    private SeedDataLoader seedDataLoader;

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

    @AfterEach
    void cleanDatabase() {
        reservationRepository.deleteAll();
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        librarianRepository.deleteAll();
        memberRepository.deleteAll();
        bookCopyRepository.deleteAll();
        bookRepository.deleteAll();
    }

    private void assertAllTablesEmpty() {
        assertThat(bookRepository.count()).isZero();
        assertThat(bookCopyRepository.count()).isZero();
        assertThat(memberRepository.count()).isZero();
        assertThat(librarianRepository.count()).isZero();
        assertThat(loanRepository.count()).isZero();
        assertThat(fineRepository.count()).isZero();
        assertThat(reservationRepository.count()).isZero();
    }

    @Test
    @Order(1)
    @DisplayName("AC-3: Startup runner leaves database empty when lms.seed.enabled=false")
    void startupWithSeedDisabledLeavesDatabaseEmpty() {
        assertAllTablesEmpty();
    }

    @Test
    @Order(2)
    @DisplayName("AC-3: Skips loading when any domain table is already populated")
    void skipsLoadingWhenPartiallyPopulated() {
        librarianRepository.save(new Librarian("syn-lib-existing", "Existing Librarian", "existing@synthetic.lms.local"));

        boolean loaded = seedDataLoader.loadIfEmpty();

        assertThat(loaded).isFalse();
        assertThat(librarianRepository.count()).isEqualTo(1L);
        assertThat(bookRepository.count()).isZero();
    }

    @Test
    @Order(3)
    @DisplayName("Rolls back entire seed transaction when copies.json references an unknown isbn13")
    void rollsBackTransactionOnUnknownIsbnReference(@TempDir Path tempDir) throws IOException {
        Files.copy(Path.of("data/seed/books-openlibrary.json"), tempDir.resolve("books-openlibrary.json"));
        Files.writeString(tempDir.resolve("copies.json"),
                "[{\"barcode\":\"LMS-COPY-9999\",\"isbn13\":\"9999999999999\",\"status\":\"AVAILABLE\"}]");
        Files.writeString(tempDir.resolve("members.json"), "[]");
        Files.writeString(tempDir.resolve("librarians.json"), "[]");
        Files.writeString(tempDir.resolve("loans.json"), "[]");
        Files.writeString(tempDir.resolve("fines.json"), "[]");
        Files.writeString(tempDir.resolve("reservations.json"), "[]");

        assertThatThrownBy(() -> seedDataLoader.loadFrom(tempDir))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("9999999999999");

        assertAllTablesEmpty();
    }

    @Test
    @Order(4)
    @DisplayName("Rolls back entire seed transaction when fines.json memberId mismatches its loan's memberId")
    void rollsBackTransactionOnFineMemberMismatch(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("books-openlibrary.json"),
                "[{\"isbn13\":\"9780002614511\",\"title\":\"Test\",\"subtitle\":null,\"authors\":[\"Author\"],"
                        + "\"publisher\":\"Pub\",\"firstPublishYear\":2020,\"category\":\"Fiction\",\"subjects\":[\"Fic\"],"
                        + "\"pageCount\":100,\"coverId\":1,\"coverUrl\":\"https://example.com/1.jpg\","
                        + "\"openLibraryWorkKey\":\"/works/OL1W\",\"referenceOnly\":false}]");
        Files.writeString(tempDir.resolve("copies.json"),
                "[{\"barcode\":\"LMS-COPY-1001\",\"isbn13\":\"9780002614511\",\"status\":\"AVAILABLE\"}]");
        Files.writeString(tempDir.resolve("members.json"),
                "[{\"memberId\":\"SYN-STU-0001\",\"firstName\":\"A\",\"lastName\":\"B\","
                        + "\"email\":\"a@synthetic.lms.local\",\"memberType\":\"STUDENT\",\"status\":\"ACTIVE\","
                        + "\"department\":\"CS\",\"registeredOn\":\"2026-10-01\"}]");
        Files.writeString(tempDir.resolve("librarians.json"), "[]");
        Files.writeString(tempDir.resolve("loans.json"),
                "[{\"loanId\":\"LOAN-0001\",\"memberId\":\"SYN-STU-0001\",\"copyBarcode\":\"LMS-COPY-1001\","
                        + "\"checkoutDate\":\"2026-09-01\",\"dueDate\":\"2026-10-01\",\"returnDate\":\"2026-10-10\","
                        + "\"lostReportedOn\":null,\"status\":\"RETURNED\",\"renewalCount\":0,\"renewedOn\":null}]");
        Files.writeString(tempDir.resolve("fines.json"),
                "[{\"fineId\":\"FINE-0001\",\"loanId\":\"LOAN-0001\",\"memberId\":\"SYN-STU-9999\","
                        + "\"overdueDays\":9,\"amount\":\"2.25\",\"currency\":\"TRY\",\"status\":\"UNPAID\","
                        + "\"assessedOn\":\"2026-10-10\",\"settledOn\":null,\"settledBy\":null}]");
        Files.writeString(tempDir.resolve("reservations.json"), "[]");

        assertThatThrownBy(() -> seedDataLoader.loadFrom(tempDir))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SYN-STU-9999");

        assertAllTablesEmpty();
    }
}
