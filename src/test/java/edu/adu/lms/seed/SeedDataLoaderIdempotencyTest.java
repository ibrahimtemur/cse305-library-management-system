/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies LMS-002 AC-3 idempotency when SeedDataLoader runs against an already populated database.
 */
package edu.adu.lms.seed;

import edu.adu.lms.domain.Loan;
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
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "lms.seed.enabled=true",
        "lms.seed.location=data/seed",
        "spring.datasource.url=jdbc:h2:mem:lms_seed_idempotent;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class SeedDataLoaderIdempotencyTest {

    private static final LocalDate FIXED_TODAY = LocalDate.of(2026, 12, 1);

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(FIXED_TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        }
    }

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

    @Test
    @DisplayName("AC-3: Second invocation skips loading and preserves exact counts and already-shifted dates")
    void secondRunSkipsAndDoesNotDuplicateOrDoubleShift() {
        Loan sampleLoanBefore = loanRepository.findByLoanId("LOAN-0001").orElseThrow();
        LocalDate checkoutBefore = sampleLoanBefore.getCheckoutDate();

        boolean loadedSecondTime = seedDataLoader.loadIfEmpty();

        assertThat(loadedSecondTime).isFalse();
        assertThat(bookRepository.count()).isEqualTo(782L);
        assertThat(bookCopyRepository.count()).isEqualTo(1706L);
        assertThat(memberRepository.count()).isEqualTo(60L);
        assertThat(librarianRepository.count()).isEqualTo(3L);
        assertThat(loanRepository.count()).isEqualTo(164L);
        assertThat(fineRepository.count()).isEqualTo(47L);
        assertThat(reservationRepository.count()).isEqualTo(22L);

        Loan sampleLoanAfter = loanRepository.findByLoanId("LOAN-0001").orElseThrow();
        assertThat(sampleLoanAfter.getCheckoutDate()).isEqualTo(checkoutBefore);
    }
}
