/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Synchronous GoF Observer listener promoting the next WAITING reservation or freeing the copy on BookReturnedEvent (LMS-017).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Reservation;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BookReturnedEventListener {

    private final ReservationService reservationService;

    public BookReturnedEventListener(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @EventListener
    public void onBookReturned(BookReturnedEvent event) {
        Optional<Reservation> promoted = reservationService.promoteNextWaitingOnCopyReturn(
                event.getIsbn13(),
                event.getCopyBarcode(),
                event.getReturnDate()
        );
        promoted.ifPresent(r -> event.markPromoted(
                r.getReservationId(),
                r.getMember().getMemberId(),
                r.getHoldUntil()
        ));
    }
}
