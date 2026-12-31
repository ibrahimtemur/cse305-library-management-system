/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for BookReturnedEventListener GoF Observer delegation (LMS-017).
 */
package edu.adu.lms.unit;

import edu.adu.lms.circulation.BookReturnedEvent;
import edu.adu.lms.circulation.BookReturnedEventListener;
import edu.adu.lms.circulation.ReservationService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.domain.enums.ReservationStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookReturnedEventListenerUnitTest {

    @Mock
    private ReservationService reservationService;

    @InjectMocks
    private BookReturnedEventListener listener;

    private static final LocalDate RETURN_DATE = LocalDate.of(2026, 12, 31);

    @Test
    @DisplayName("onBookReturned marks event promoted when next WAITING reservation exists")
    void marksPromotedWhenWaitingExists() {
        Member m = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", RETURN_DATE);
        Book b = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        Reservation r = new Reservation("RES-0001", m, b, null, 1, ReservationStatus.READY, RETURN_DATE.minusDays(5), RETURN_DATE, RETURN_DATE.plusDays(3));
        BookReturnedEvent event = new BookReturnedEvent("9780132350884", "LMS-COPY-1001", RETURN_DATE);

        when(reservationService.promoteNextWaitingOnCopyReturn("9780132350884", "LMS-COPY-1001", RETURN_DATE))
                .thenReturn(Optional.of(r));

        listener.onBookReturned(event);

        assertThat(event.isPromotedToHold()).isTrue();
        assertThat(event.getPromotedReservationId()).isEqualTo("RES-0001");
        assertThat(event.getPromotedMemberId()).isEqualTo("SYN-STU-0001");
        assertThat(event.getHoldUntil()).isEqualTo(RETURN_DATE.plusDays(3));
    }

    @Test
    @DisplayName("onBookReturned leaves event unpromoted when queue is empty")
    void leavesUnpromotedWhenNoWaiting() {
        BookReturnedEvent event = new BookReturnedEvent("9780132350884", "LMS-COPY-1001", RETURN_DATE);
        when(reservationService.promoteNextWaitingOnCopyReturn("9780132350884", "LMS-COPY-1001", RETURN_DATE))
                .thenReturn(Optional.empty());

        listener.onBookReturned(event);

        assertThat(event.isPromotedToHold()).isFalse();
        assertThat(event.getPromotedReservationId()).isNull();
    }
}
