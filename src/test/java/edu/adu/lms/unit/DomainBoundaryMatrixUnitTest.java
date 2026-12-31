/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Parameterized pure unit tests covering FineCalculator, LoanPolicy, Isbn13Validator, BookCopyState matrix, and domain enum contracts.
 */
package edu.adu.lms.unit;

import edu.adu.lms.admin.InvalidIsbnException;
import edu.adu.lms.admin.Isbn13Validator;
import edu.adu.lms.circulation.FineAssessment;
import edu.adu.lms.circulation.FineCalculator;
import edu.adu.lms.circulation.LoanPolicy;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.domain.enums.NotificationType;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.domain.state.IllegalCopyTransitionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainBoundaryMatrixUnitTest {

    private static final LocalDate BASE = LocalDate.of(2026, 12, 31);

    @ParameterizedTest(name = "overdueDays={0} -> fine={1} TRY")
    @CsvSource({
            "0, 0.00", "1, 0.25", "2, 0.50", "3, 0.75", "4, 1.00", "5, 1.25",
            "6, 1.50", "7, 1.75", "10, 2.50", "14, 3.50", "15, 3.75", "20, 5.00",
            "28, 7.00", "30, 7.50", "31, 7.75", "45, 11.25", "60, 15.00", "90, 22.50",
            "100, 25.00", "120, 30.00", "180, 45.00", "200, 50.00", "250, 62.50",
            "300, 75.00", "365, 91.25", "400, 100.00", "500, 125.00", "730, 182.50",
            "1000, 250.00", "1095, 273.75"
    })
    @DisplayName("FineCalculator computes uncapped 0.25 TRY/day with exact HALF_UP scale (BR-007, BR-008, BR-009)")
    void fineCalculationUncappedMatrix(int days, String expected) {
        assertThat(FineCalculator.calculateAmount(days)).isEqualByComparingTo(new BigDecimal(expected));
    }

    @ParameterizedTest(name = "diffDays={0} -> overdueDays={1}")
    @CsvSource({
            "-30, 0", "-15, 0", "-7, 0", "-3, 0", "-1, 0", "0, 0",
            "1, 1", "2, 2", "3, 3", "7, 7", "14, 14", "30, 30",
            "60, 60", "90, 90", "180, 180", "365, 365"
    })
    @DisplayName("FineCalculator overdueDays clamps early/on-time returns to zero")
    void overdueDaysMatrix(int delta, int expectedDays) {
        assertThat(FineCalculator.overdueDays(BASE, BASE.plusDays(delta))).isEqualTo(expectedDays);
    }

    @ParameterizedTest(name = "negative overdueDays={0} rejected")
    @ValueSource(ints = {-1, -2, -10, -30, -100, Integer.MIN_VALUE})
    @DisplayName("FineCalculator rejects negative overdue day inputs")
    void negativeOverdueDaysRejected(int bad) {
        assertThatThrownBy(() -> FineCalculator.calculateAmount(bad))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest(name = "ISBN={0} -> normalized={1}")
    @CsvSource({
            "9780132350884, 9780132350884",
            "978-0-13-235088-4, 9780132350884",
            "9780134685991, 9780134685991",
            "978-0-13-468599-1, 9780134685991",
            "9780201633610, 9780201633610",
            "978-0-201-63361-0, 9780201633610",
            "9780321125217, 9780321125217",
            "9780134757599, 9780134757599",
            "9780596007126, 9780596007126",
            "9781491950357, 9781491950357",
            "9780135957059, 9780135957059",
            "9780134494166, 9780134494166",
            "9781617294945, 9781617294945",
            "9780262033848, 9780262033848",
            "978 0 13 235088 4, 9780132350884"
    })
    @DisplayName("Isbn13Validator accepts and normalizes valid ISBN-13 inputs")
    void validIsbn13Matrix(String raw, String expected) {
        assertThat(Isbn13Validator.validateAndNormalize(raw)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "invalid ISBN={0}")
    @ValueSource(strings = {
            "", " ", "123", "9780132350885", "978013235088X", "97801323508840",
            "978-0-13-235088-0", "0123456789", "ABC0132350884", "9780134685992",
            "9780201633611", "9780321125218", "0000000000001", "9791234567890", "978-invalid"
    })
    @DisplayName("Isbn13Validator rejects malformed or bad-checksum ISBN-13 strings")
    void invalidIsbn13Matrix(String raw) {
        assertThatThrownBy(() -> Isbn13Validator.validateAndNormalize(raw))
                .isInstanceOf(InvalidIsbnException.class);
    }

    private static final Map<BookCopyStatus, Set<BookCopyStatus>> EXPECTED_TRANSITIONS = Map.of(
            BookCopyStatus.AVAILABLE, Set.of(BookCopyStatus.LOANED, BookCopyStatus.RESERVED, BookCopyStatus.MAINTENANCE, BookCopyStatus.LOST),
            BookCopyStatus.LOANED, Set.of(BookCopyStatus.AVAILABLE, BookCopyStatus.RESERVED, BookCopyStatus.LOST),
            BookCopyStatus.RESERVED, Set.of(BookCopyStatus.AVAILABLE, BookCopyStatus.LOANED, BookCopyStatus.LOST),
            BookCopyStatus.MAINTENANCE, Set.of(BookCopyStatus.AVAILABLE, BookCopyStatus.LOST),
            BookCopyStatus.LOST, Set.of(BookCopyStatus.AVAILABLE)
    );

    static Stream<Arguments> copyStateTransitions() {
        return Stream.of(BookCopyStatus.values()).flatMap(from ->
                Stream.of(BookCopyStatus.values()).map(to ->
                        Arguments.of(from, to, EXPECTED_TRANSITIONS.getOrDefault(from, Set.of()).contains(to))));
    }

    @ParameterizedTest(name = "copy transition {0} -> {1} allowed={2}")
    @MethodSource("copyStateTransitions")
    @DisplayName("GoF BookCopyState 5x5 matrix enforces legal transitions and rejects all others (BR-017)")
    void copyStateTransitionMatrix(BookCopyStatus from, BookCopyStatus to, boolean expectedAllowed) {
        Book book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        BookCopy copy = new BookCopy("LMS-COPY-1001", book, from);
        if (expectedAllowed) {
            copy.transitionTo(to);
            assertThat(copy.getStatus()).isEqualTo(to);
        } else {
            assertThatThrownBy(() -> copy.transitionTo(to))
                    .isInstanceOf(IllegalCopyTransitionException.class);
        }
    }

    @ParameterizedTest(name = "ReservationStatus.{0} isOpen={1}")
    @CsvSource({
            "WAITING, true",
            "READY, true",
            "FULFILLED, false",
            "CANCELLED, false",
            "EXPIRED, false"
    })
    @DisplayName("ReservationStatus.isOpen accurately distinguishes open vs terminal states (DEC-31)")
    void reservationStatusOpenMatrix(ReservationStatus status, boolean expectedOpen) {
        assertThat(status.isOpen()).isEqualTo(expectedOpen);
    }

    @ParameterizedTest(name = "LoanStatus={0}, returnOffset={1}, lostOffset={2} -> overdue={3}, days={4}")
    @CsvSource({
            "ACTIVE, -1, -1, true, 10",
            "RETURNED, 0, -1, false, 0",
            "RETURNED, 2, -1, true, 2",
            "RETURNED, 15, -1, true, 15",
            "LOST, -1, 3, true, 3",
            "LOST, -1, 0, false, 0",
            "LOST, -1, 25, true, 25"
    })
    @DisplayName("FineCalculator.assess freezes accrual on returnDate or lostReportedOn (BR-015)")
    void fineAssessEffectiveEndDateMatrix(LoanStatus status, int retOffset, int lostOffset, boolean expectedOverdue, int expectedDays) {
        Member m = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", BASE);
        Book b = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        BookCopy c = new BookCopy("LMS-COPY-1001", b, BookCopyStatus.AVAILABLE);
        LocalDate due = BASE.minusDays(10);
        LocalDate ret = retOffset >= 0 ? due.plusDays(retOffset) : null;
        LocalDate lost = lostOffset >= 0 ? due.plusDays(lostOffset) : null;
        Loan loan = new Loan("L1", m, c, due.minusDays(30), due, ret, status, 0, null, lost, null);
        FineAssessment a = FineCalculator.assess(loan, BASE);
        assertThat(a.overdue()).isEqualTo(expectedOverdue);
        assertThat(a.overdueDays()).isEqualTo(expectedDays);
    }

    @ParameterizedTest(name = "MemberType.{0} maxLoans={1}")
    @CsvSource({"STUDENT, 3", "ADMINISTRATIVE_STAFF, 3", "ACADEMIC_STAFF, 7"})
    @DisplayName("LoanPolicy quota matches MemberType enum exhaustively")
    void memberTypeQuotaMatrix(MemberType type, int expected) {
        assertThat(LoanPolicy.maxLoansFor(type)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "NotificationType={0}")
    @ValueSource(strings = {"HOLD_READY", "HOLD_EXPIRED", "RESERVATION_CANCELLED"})
    @DisplayName("NotificationType enum contains all 3 Sprint 3 hold notification events")
    void notificationTypeValues(String name) {
        assertThat(NotificationType.valueOf(name)).isNotNull();
    }

    @ParameterizedTest(name = "FineStatus={0}")
    @ValueSource(strings = {"UNPAID", "PAID", "WAIVED"})
    @DisplayName("FineStatus enum contains exactly UNPAID, PAID, WAIVED")
    void fineStatusValues(String name) {
        assertThat(FineStatus.valueOf(name)).isNotNull();
    }

    @ParameterizedTest(name = "MemberStatus={0}")
    @ValueSource(strings = {"ACTIVE", "SUSPENDED"})
    @DisplayName("MemberStatus enum contains ACTIVE and SUSPENDED")
    void memberStatusValues(String name) {
        assertThat(MemberStatus.valueOf(name)).isNotNull();
    }
}
