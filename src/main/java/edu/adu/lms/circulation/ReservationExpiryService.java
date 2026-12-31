/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Clock-injected service expiring unclaimed READY holds after the 3-day pickup window and promoting next WAITING member (LMS-012, BR-013).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationExpiryService {

    public static final int HOLD_WINDOW_DAYS = 3;

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final CopyLifecycleService copyLifecycleService;
    private final NotificationService notificationService;
    private final Clock clock;

    public ReservationExpiryService(
            ReservationRepository reservationRepository,
            BookRepository bookRepository,
            CopyLifecycleService copyLifecycleService,
            NotificationService notificationService,
            Clock clock
    ) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.copyLifecycleService = copyLifecycleService;
        this.notificationService = notificationService;
        this.clock = clock;
    }

    @Transactional
    public int expireOverdueHolds() {
        LocalDate today = LocalDate.now(clock);
        // Fetch distinct sorted ISBNs BEFORE loading Reservation entities so locks precede L1 caching (REV-S3-002).
        List<String> isbnList = reservationRepository.findDistinctIsbn13sByStatusAndHoldUntilBefore(
                ReservationStatus.READY, today);
        int processed = 0;

        for (String isbn13 : isbnList) {
            bookRepository.findByIsbn13ForUpdate(isbn13);

            List<Reservation> freshReady = reservationRepository
                    .findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(isbn13, ReservationStatus.READY);

            for (Reservation expired : freshReady) {
                if (expired.getStatus() != ReservationStatus.READY
                        || expired.getHoldUntil() == null
                        || !expired.getHoldUntil().isBefore(today)) {
                    continue;
                }

                BookCopy heldCopy = expired.getReadyCopy();
                expired.setReadyCopy(null);
                expired.setQueuePosition(null);
                expired.setStatus(ReservationStatus.EXPIRED);
                expired.setClosedOn(today);
                reservationRepository.saveAndFlush(expired);

                notificationService.createHoldExpiredNotification(expired);

                if (heldCopy != null) {
                    List<Reservation> waiting = reservationRepository
                            .findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(
                                    isbn13, ReservationStatus.WAITING
                            );
                    // Only promote next WAITING when no other READY hold exists on this title (REV-S3-001).
                    if (!waiting.isEmpty() && !reservationRepository.existsByBookIsbn13AndStatus(isbn13, ReservationStatus.READY)) {
                        Reservation next = waiting.get(0);
                        LocalDate holdUntil = today.plusDays(HOLD_WINDOW_DAYS);
                        next.setStatus(ReservationStatus.READY);
                        next.setQueuePosition(1);
                        next.setReadyCopy(heldCopy);
                        next.setReadyOn(today);
                        next.setHoldUntil(holdUntil);
                        reservationRepository.saveAndFlush(next);
                        notificationService.createHoldReadyNotification(next, heldCopy.getBarcode(), holdUntil);
                    } else if (heldCopy.getStatus() == BookCopyStatus.RESERVED) {
                        copyLifecycleService.changeStatus(heldCopy.getBarcode(), BookCopyStatus.AVAILABLE);
                    }
                }

                compactOpenQueue(isbn13);
                processed++;
            }
        }

        return processed;
    }

    private void compactOpenQueue(String isbn13) {
        List<Reservation> open = reservationRepository
                .findByBookIsbn13AndStatusInOrderByQueuePositionAscCreatedOnAscIdAsc(
                        isbn13, List.of(ReservationStatus.READY, ReservationStatus.WAITING)
                );
        int pos = 1;
        for (Reservation r : open) {
            if (r.getQueuePosition() == null || r.getQueuePosition() != pos) {
                r.setQueuePosition(pos);
                reservationRepository.saveAndFlush(r);
            }
            pos++;
        }
    }
}
