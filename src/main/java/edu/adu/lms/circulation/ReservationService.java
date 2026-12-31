/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Application service managing title-level FIFO reservations, hold promotion, cancellation, and checkout fulfillment (LMS-017, LMS-012, DEC-31).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import edu.adu.lms.security.MemberCirculationGuard;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    public static final List<ReservationStatus> OPEN_STATUSES =
            List.of(ReservationStatus.READY, ReservationStatus.WAITING);

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final LibrarianRepository librarianRepository;
    private final MemberCirculationGuard memberCirculationGuard;
    private final CopyLifecycleService copyLifecycleService;
    private final NotificationService notificationService;
    private final ReservationExpiryService reservationExpiryService;
    private final NaturalIdGenerator idGenerator;
    private final Clock clock;

    public ReservationService(
            ReservationRepository reservationRepository,
            BookRepository bookRepository,
            BookCopyRepository bookCopyRepository,
            MemberRepository memberRepository,
            LoanRepository loanRepository,
            FineRepository fineRepository,
            LibrarianRepository librarianRepository,
            MemberCirculationGuard memberCirculationGuard,
            CopyLifecycleService copyLifecycleService,
            NotificationService notificationService,
            ReservationExpiryService reservationExpiryService,
            NaturalIdGenerator idGenerator,
            Clock clock
    ) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.librarianRepository = librarianRepository;
        this.memberCirculationGuard = memberCirculationGuard;
        this.copyLifecycleService = copyLifecycleService;
        this.notificationService = notificationService;
        this.reservationExpiryService = reservationExpiryService;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    @Transactional
    public Reservation placeReservation(String memberId, String isbn13) {
        reservationExpiryService.expireOverdueHolds();

        String normalizedMemberId = memberId == null ? "" : memberId.trim();
        String normalizedIsbn = isbn13 == null ? "" : isbn13.trim();
        LocalDate today = LocalDate.now(clock);

        Book book = bookRepository.findByIsbn13ForUpdate(normalizedIsbn)
                .orElseThrow(() -> new ReservationRejectedException(
                        "BOOK_NOT_FOUND", "Book ISBN '" + normalizedIsbn + "' was not found."));

        if (book.isReferenceOnly()) {
            throw new ReservationRejectedException(
                    "REFERENCE_ONLY", "Reference works cannot be reserved (BR-014).");
        }

        Member member = memberRepository.findByMemberIdIgnoreCase(normalizedMemberId)
                .orElseThrow(() -> new ReservationRejectedException(
                        "MEMBER_NOT_FOUND", "Member '" + normalizedMemberId + "' was not found."));

        if (!memberCirculationGuard.canBorrow(member.getStatus())) {
            throw new ReservationRejectedException(
                    "MEMBER_SUSPENDED", "Suspended members cannot place reservations (BR-011).");
        }

        if (loanRepository.existsByMemberMemberIdAndStatusAndDueDateBefore(
                member.getMemberId(), LoanStatus.ACTIVE, today)) {
            throw new ReservationRejectedException(
                    "OVERDUE_LOAN", "Resolve overdue active loan(s) before placing a reservation (BR-011).");
        }

        BigDecimal unpaidTotal = fineRepository.findByLoanMemberMemberIdAndStatus(member.getMemberId(), FineStatus.UNPAID)
                .stream()
                .map(Fine::getAmount)
                .filter(a -> a != null && a.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (unpaidTotal.compareTo(BigDecimal.ZERO) > 0) {
            throw new ReservationRejectedException(
                    "UNPAID_FINE", "Settle unpaid fine balance (" + unpaidTotal.toPlainString()
                    + " TRY) before placing a reservation (BR-011).");
        }

        long availableCount = bookCopyRepository.countByBookIsbn13AndStatus(book.getIsbn13(), BookCopyStatus.AVAILABLE);
        if (availableCount > 0) {
            throw new ReservationRejectedException(
                    "COPY_AVAILABLE", "Cannot reserve while " + availableCount
                    + " copy/copies are AVAILABLE on shelf (BR-012).");
        }

        boolean alreadyHasActiveLoan = loanRepository.findByMemberMemberIdAndStatus(member.getMemberId(), LoanStatus.ACTIVE)
                .stream()
                .anyMatch(l -> l.getBookCopy().getBook().getIsbn13().equals(book.getIsbn13()));
        if (alreadyHasActiveLoan) {
            throw new ReservationRejectedException(
                    "ACTIVE_LOAN_EXISTS", "You already hold an active loan for this title (BR-012).");
        }

        if (reservationRepository.existsByMemberMemberIdAndBookIsbn13AndStatusIn(
                member.getMemberId(), book.getIsbn13(), OPEN_STATUSES)) {
            throw new ReservationRejectedException(
                    "DUPLICATE_RESERVATION", "You already have an open reservation for this title (BR-012).");
        }

        int nextPosition = Math.toIntExact(
                reservationRepository.countByBookIsbn13AndStatusIn(book.getIsbn13(), OPEN_STATUSES)
        ) + 1;

        Reservation reservation = new Reservation(
                idGenerator.nextReservationId(),
                member,
                book,
                null,
                nextPosition,
                ReservationStatus.WAITING,
                today,
                null,
                null
        );
        return reservationRepository.saveAndFlush(reservation);
    }

    @Transactional
    public Optional<Reservation> promoteNextWaitingOnCopyReturn(String isbn13, String copyBarcode, LocalDate returnDate) {
        bookRepository.findByIsbn13ForUpdate(isbn13);

        List<Reservation> waiting = reservationRepository
                .findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(
                        isbn13, ReservationStatus.WAITING
                );

        // Enforce single active READY hold per title policy so pos-2 never receives an un-borrowable hold (REV-S3-001).
        if (waiting.isEmpty() || reservationRepository.existsByBookIsbn13AndStatus(isbn13, ReservationStatus.READY)) {
            copyLifecycleService.changeStatus(copyBarcode, BookCopyStatus.AVAILABLE);
            return Optional.empty();
        }

        BookCopy promotedCopy = copyLifecycleService.changeStatus(copyBarcode, BookCopyStatus.RESERVED);
        Reservation head = waiting.get(0);
        LocalDate holdUntil = returnDate.plusDays(ReservationExpiryService.HOLD_WINDOW_DAYS);
        head.setStatus(ReservationStatus.READY);
        head.setQueuePosition(1);
        head.setReadyCopy(promotedCopy);
        head.setReadyOn(returnDate);
        head.setHoldUntil(holdUntil);
        reservationRepository.saveAndFlush(head);

        compactOpenQueue(isbn13);
        notificationService.createHoldReadyNotification(head, promotedCopy.getBarcode(), holdUntil);
        return Optional.of(head);
    }

    @Transactional
    public Reservation cancelReservation(
            String reservationId,
            String actorMemberId,
            String actorLibrarianUsername
    ) {
        String cleanId = reservationId == null ? "" : reservationId.trim();
        // Resolve scalar ISBN and acquire book lock BEFORE loading entity to prevent stale concurrent cancels (REV-S3-002).
        String isbn13 = reservationRepository.findBookIsbn13ByReservationId(cleanId)
                .orElseThrow(() -> new ReservationRejectedException(
                        "RESERVATION_NOT_FOUND", "Reservation '" + reservationId + "' was not found."));
        bookRepository.findByIsbn13ForUpdate(isbn13);

        reservationExpiryService.expireOverdueHolds();

        Reservation reservation = reservationRepository.findByReservationIdWithDetails(cleanId)
                .orElseThrow(() -> new ReservationRejectedException(
                        "RESERVATION_NOT_FOUND", "Reservation '" + reservationId + "' was not found."));

        // Enforce ownership BEFORE terminal status check to prevent IDOR status leakage (REV-S3-008).
        boolean byLibrarian = actorLibrarianUsername != null && !actorLibrarianUsername.isBlank();
        if (!byLibrarian) {
            if (actorMemberId == null || !reservation.getMember().getMemberId().equalsIgnoreCase(actorMemberId.trim())) {
                throw new AccessDeniedException("You may only cancel your own reservations.");
            }
        }

        if (!reservation.getStatus().isOpen()) {
            throw new ReservationRejectedException(
                    "RESERVATION_CLOSED", "Reservation " + reservation.getReservationId()
                    + " is already " + reservation.getStatus() + ".");
        }

        BookCopy heldCopy = reservation.getReadyCopy();
        reservation.setReadyCopy(null);
        reservation.setQueuePosition(null);
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setClosedOn(LocalDate.now(clock));
        if (byLibrarian) {
            Librarian librarian = librarianRepository.findByUsernameIgnoreCase(actorLibrarianUsername.trim())
                    .orElse(null);
            reservation.setClosedBy(librarian);
        }
        reservationRepository.saveAndFlush(reservation);

        if (heldCopy != null) {
            List<Reservation> waiting = reservationRepository
                    .findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(
                            isbn13, ReservationStatus.WAITING
                    );
            if (!waiting.isEmpty() && !reservationRepository.existsByBookIsbn13AndStatus(isbn13, ReservationStatus.READY)) {
                Reservation next = waiting.get(0);
                LocalDate today = LocalDate.now(clock);
                LocalDate holdUntil = today.plusDays(ReservationExpiryService.HOLD_WINDOW_DAYS);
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
        notificationService.createReservationCancelledNotification(reservation, byLibrarian);
        return reservation;
    }

    @Transactional
    public void fulfillReadyReservationOnCheckout(Member member, BookCopy copy, Loan loan, LocalDate checkoutDate) {
        Reservation hold = reservationRepository.findByReadyCopyBarcode(copy.getBarcode())
                .orElseThrow(() -> new ReservationRejectedException(
                        "HOLD_NOT_FOUND", "Expected READY hold for copy " + copy.getBarcode() + " was not found (BR-013)."));
        if (hold.getStatus() != ReservationStatus.READY
                || !Integer.valueOf(1).equals(hold.getQueuePosition())
                || hold.getHoldUntil() == null
                || checkoutDate.isAfter(hold.getHoldUntil())
                || !hold.getMember().getMemberId().equalsIgnoreCase(member.getMemberId())) {
            throw new ReservationRejectedException(
                    "HOLD_OWNER_MISMATCH", "Copy " + copy.getBarcode() + " is not validly held for member " + member.getMemberId() + " (BR-013).");
        }
        hold.setReadyCopy(null);
        hold.setQueuePosition(null);
        hold.setFulfilledLoan(loan);
        hold.setStatus(ReservationStatus.FULFILLED);
        hold.setClosedOn(checkoutDate);
        reservationRepository.saveAndFlush(hold);

        compactOpenQueue(copy.getBook().getIsbn13());
    }

    @Transactional(readOnly = true)
    public List<Reservation> listAllForDesk(String filter) {
        List<Reservation> all = reservationRepository.findAllWithDetails();
        if (filter == null || filter.isBlank() || "OPEN".equalsIgnoreCase(filter)) {
            return all.stream().filter(r -> r.getStatus().isOpen()).toList();
        }
        if ("HISTORY".equalsIgnoreCase(filter)) {
            return all.stream().filter(r -> !r.getStatus().isOpen()).toList();
        }
        if ("ALL".equalsIgnoreCase(filter)) {
            return all;
        }
        try {
            ReservationStatus target = ReservationStatus.valueOf(filter.trim().toUpperCase());
            return all.stream().filter(r -> r.getStatus() == target).toList();
        } catch (IllegalArgumentException ex) {
            return all.stream().filter(r -> r.getStatus().isOpen()).toList();
        }
    }

    @Transactional(readOnly = true)
    public boolean hasOpenReservationForBook(String isbn13) {
        return reservationRepository.existsByBookIsbn13AndStatusIn(isbn13, OPEN_STATUSES);
    }

    @Transactional(readOnly = true)
    public long countOpenForBook(String isbn13) {
        return reservationRepository.countByBookIsbn13AndStatusIn(isbn13, OPEN_STATUSES);
    }

    @Transactional(readOnly = true)
    public boolean memberHasOpenReservation(String memberId, String isbn13) {
        if (memberId == null || memberId.isBlank()) {
            return false;
        }
        return reservationRepository.existsByMemberMemberIdAndBookIsbn13AndStatusIn(
                memberId.trim(), isbn13, OPEN_STATUSES
        );
    }

    private void compactOpenQueue(String isbn13) {
        List<Reservation> open = reservationRepository
                .findByBookIsbn13AndStatusInOrderByQueuePositionAscCreatedOnAscIdAsc(
                        isbn13, OPEN_STATUSES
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
