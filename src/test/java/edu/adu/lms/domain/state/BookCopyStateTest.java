/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Unit tests verifying all 25 GoF BookCopyState transitions and illegal transition messaging (LMS-005 AC-d).
 */
package edu.adu.lms.domain.state;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookCopyStateTest {

    private static final Map<BookCopyStatus, Set<BookCopyStatus>> EXPECTED_ALLOWED = Map.of(
            BookCopyStatus.AVAILABLE, EnumSet.of(
                    BookCopyStatus.LOANED,
                    BookCopyStatus.RESERVED,
                    BookCopyStatus.MAINTENANCE,
                    BookCopyStatus.LOST
            ),
            BookCopyStatus.LOANED, EnumSet.of(
                    BookCopyStatus.AVAILABLE,
                    BookCopyStatus.RESERVED,
                    BookCopyStatus.LOST
            ),
            BookCopyStatus.RESERVED, EnumSet.of(
                    BookCopyStatus.LOANED,
                    BookCopyStatus.AVAILABLE,
                    BookCopyStatus.LOST
            ),
            BookCopyStatus.MAINTENANCE, EnumSet.of(
                    BookCopyStatus.AVAILABLE,
                    BookCopyStatus.LOST
            ),
            BookCopyStatus.LOST, EnumSet.of(
                    BookCopyStatus.AVAILABLE
            )
    );

    static Stream<Arguments> all25Transitions() {
        return Stream.of(BookCopyStatus.values())
                .flatMap(from -> Stream.of(BookCopyStatus.values())
                        .map(to -> Arguments.of(from, to, EXPECTED_ALLOWED.get(from).contains(to))));
    }

    @ParameterizedTest(name = "{0} -> {1} should be allowed={2}")
    @MethodSource("all25Transitions")
    @DisplayName("AC-d: Full 5x5 GoF BookCopyState transition matrix matches BR-017")
    void fullTransitionMatrixMatchesDesign(BookCopyStatus from, BookCopyStatus to, boolean expectedAllowed) {
        BookCopy copy = new BookCopy("LMS-COPY-9000", dummyBook(), from);
        BookCopyState state = BookCopyStates.of(from);

        assertThat(state.status()).isEqualTo(from);
        assertThat(state.canTransitionTo(to)).isEqualTo(expectedAllowed);

        if (expectedAllowed) {
            copy.transitionTo(to);
            assertThat(copy.getStatus()).isEqualTo(to);
            assertThat(copy.currentState().status()).isEqualTo(to);
        } else {
            assertThatThrownBy(() -> copy.transitionTo(to))
                    .isInstanceOf(IllegalCopyTransitionException.class)
                    .hasMessageContaining("LMS-COPY-9000")
                    .hasMessageContaining(from.name())
                    .hasMessageContaining(to.name());
            assertThat(copy.getStatus()).isEqualTo(from);
        }
    }

    @Test
    @DisplayName("AC-d: LOANED -> MAINTENANCE is rejected with explicit domain exception message")
    void loanedToMaintenanceIsRejectedWithClearMessage() {
        BookCopy copy = new BookCopy("LMS-COPY-1001", dummyBook(), BookCopyStatus.LOANED);

        assertThatThrownBy(() -> copy.transitionTo(BookCopyStatus.MAINTENANCE))
                .isInstanceOf(IllegalCopyTransitionException.class)
                .hasMessage("Cannot change copy LMS-COPY-1001 from LOANED to MAINTENANCE");
        assertThat(copy.getStatus()).isEqualTo(BookCopyStatus.LOANED);
    }

    @Test
    @DisplayName("AC-d: Null target state or null source state is rejected")
    void nullTargetOrSourceIsRejected() {
        BookCopy copy = new BookCopy("LMS-COPY-1002", dummyBook(), BookCopyStatus.AVAILABLE);

        assertThatThrownBy(() -> copy.transitionTo(null))
                .isInstanceOf(IllegalCopyTransitionException.class);
        assertThatThrownBy(() -> BookCopyStates.of(null))
                .isInstanceOf(IllegalCopyTransitionException.class);
    }

    private static Book dummyBook() {
        return new Book(
                "9789999999007",
                "Test Title",
                null,
                List.of("Test Author"),
                "ADU Press",
                2025,
                "Computer Science",
                List.of("Testing"),
                100,
                null,
                null,
                null,
                false
        );
    }
}
