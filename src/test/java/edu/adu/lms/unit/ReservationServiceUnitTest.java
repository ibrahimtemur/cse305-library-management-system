/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for ReservationService FIFO placement, promotion, and cancellation (LMS-017, LMS-012).
 */
package edu.adu.lms.unit;

import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.circulation.NaturalIdGenerator;
import edu.adu.lms.circulation.NotificationService;
import edu.adu.lms.circulation.ReservationExpiryService;
import edu.adu.lms.circulation.ReservationRejectedException;
import edu.adu.lms.circulation.ReservationService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.Reservation;
import edu.adu.lms.domain.enums.BookCopyStatus;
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
import edu.adu.lms.security.MemberCirculationGuard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock private ReservationRepository reservationRepository;
    @Mock private BookRepository bookRepository;
    @Mock private BookCopyRepository bookCopyRepository;
    @Mock private MemberRepository memberRepository;
    @Mock private LoanRepository loanRepository;
    @Mock private FineRepository fineRepository;
    @Mock private LibrarianRepository librarianRepository;
    @Mock private MemberCirculationGuard memberCirculationGuard;
    @Mock private CopyLifecycleService copyLifecycleService;
    @Mock private NotificationService notificationService;
    @Mock private ReservationExpiryService reservationExpiryService;
    @Mock private NaturalIdGenerator idGenerator;

    private ReservationService service;
    private Member member;
    private Book book;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new ReservationService(reservationRepository, bookRepository, bookCopyRepository,
                memberRepository, loanRepository, fineRepository, librarianRepository,
                memberCirculationGuard, copyLifecycleService, notificationService,
                reservationExpiryService, idGenerator, clock);
        member = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
    }

    @Test
    @DisplayName("placeReservation creates WAITING entry at next FIFO position when zero copies available")
    void placeReservationFifo() {
        when(bookRepository.findByIsbn13ForUpdate(book.getIsbn13())).thenReturn(Optional.of(book));
        when(memberRepository.findByMemberIdIgnoreCase("SYN-STU-0001")).thenReturn(Optional.of(member));
        when(memberCirculationGuard.canBorrow(MemberStatus.ACTIVE)).thenReturn(true);
        when(loanRepository.existsByMemberMemberIdAndStatusAndDueDateBefore("SYN-STU-0001", LoanStatus.ACTIVE, TODAY)).thenReturn(false);
        when(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-0001", edu.adu.lms.domain.enums.FineStatus.UNPAID)).thenReturn(List.of());
        when(bookCopyRepository.countByBookIsbn13AndStatus(book.getIsbn13(), BookCopyStatus.AVAILABLE)).thenReturn(0L);
        when(loanRepository.findByMemberMemberIdAndStatus("SYN-STU-0001", LoanStatus.ACTIVE)).thenReturn(List.of());
        when(reservationRepository.existsByMemberMemberIdAndBookIsbn13AndStatusIn("SYN-STU-0001", book.getIsbn13(), ReservationService.OPEN_STATUSES)).thenReturn(false);
        when(reservationRepository.countByBookIsbn13AndStatusIn(book.getIsbn13(), ReservationService.OPEN_STATUSES)).thenReturn(2L);
        when(idGenerator.nextReservationId()).thenReturn("RES-0050");
        when(reservationRepository.saveAndFlush(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));

        Reservation res = service.placeReservation("SYN-STU-0001", book.getIsbn13());
        assertThat(res.getReservationId()).isEqualTo("RES-0050");
        assertThat(res.getStatus()).isEqualTo(ReservationStatus.WAITING);
        assertThat(res.getQueuePosition()).isEqualTo(3);
    }

    @Test
    @DisplayName("placeReservation rejects referenceOnly, suspended, and available-copy titles")
    void placeReservationRejections() {
        book.setReferenceOnly(true);
        when(bookRepository.findByIsbn13ForUpdate(book.getIsbn13())).thenReturn(Optional.of(book));
        assertThatThrownBy(() -> service.placeReservation("SYN-STU-0001", book.getIsbn13()))
                .isInstanceOf(ReservationRejectedException.class).extracting("code").isEqualTo("REFERENCE_ONLY");

        book.setReferenceOnly(false);
        when(memberRepository.findByMemberIdIgnoreCase("SYN-STU-0001")).thenReturn(Optional.of(member));
        when(memberCirculationGuard.canBorrow(MemberStatus.ACTIVE)).thenReturn(false);
        assertThatThrownBy(() -> service.placeReservation("SYN-STU-0001", book.getIsbn13()))
                .isInstanceOf(ReservationRejectedException.class).extracting("code").isEqualTo("MEMBER_SUSPENDED");

        when(memberCirculationGuard.canBorrow(MemberStatus.ACTIVE)).thenReturn(true);
        when(loanRepository.existsByMemberMemberIdAndStatusAndDueDateBefore("SYN-STU-0001", LoanStatus.ACTIVE, TODAY)).thenReturn(false);
        when(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-0001", edu.adu.lms.domain.enums.FineStatus.UNPAID)).thenReturn(List.of());
        when(bookCopyRepository.countByBookIsbn13AndStatus(book.getIsbn13(), BookCopyStatus.AVAILABLE)).thenReturn(1L);
        assertThatThrownBy(() -> service.placeReservation("SYN-STU-0001", book.getIsbn13()))
                .isInstanceOf(ReservationRejectedException.class).extracting("code").isEqualTo("COPY_AVAILABLE");
    }

    @Test
    @DisplayName("promoteNextWaitingOnCopyReturn sets copy AVAILABLE when queue empty, RESERVED + HOLD_READY when queued")
    void promoteOnReturn() {
        when(bookRepository.findByIsbn13ForUpdate(book.getIsbn13())).thenReturn(Optional.of(book));
        when(reservationRepository.findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(book.getIsbn13(), ReservationStatus.WAITING))
                .thenReturn(List.of());
        assertThat(service.promoteNextWaitingOnCopyReturn(book.getIsbn13(), "LMS-COPY-1001", TODAY)).isEmpty();
        verify(copyLifecycleService).changeStatus("LMS-COPY-1001", BookCopyStatus.AVAILABLE);

        BookCopy copy = new BookCopy("LMS-COPY-1001", book, BookCopyStatus.RESERVED);
        Reservation waiting = new Reservation("RES-1", member, book, null, 1, ReservationStatus.WAITING, TODAY.minusDays(2), null, null);
        when(reservationRepository.findByBookIsbn13AndStatusOrderByQueuePositionAscCreatedOnAscIdAsc(book.getIsbn13(), ReservationStatus.WAITING))
                .thenReturn(List.of(waiting));
        when(reservationRepository.existsByBookIsbn13AndStatus(book.getIsbn13(), ReservationStatus.READY)).thenReturn(false);
        when(copyLifecycleService.changeStatus("LMS-COPY-1001", BookCopyStatus.RESERVED)).thenReturn(copy);
        when(reservationRepository.findByBookIsbn13AndStatusInOrderByQueuePositionAscCreatedOnAscIdAsc(book.getIsbn13(), ReservationService.OPEN_STATUSES))
                .thenReturn(List.of(waiting));

        Optional<Reservation> promoted = service.promoteNextWaitingOnCopyReturn(book.getIsbn13(), "LMS-COPY-1001", TODAY);
        assertThat(promoted).isPresent();
        assertThat(promoted.get().getStatus()).isEqualTo(ReservationStatus.READY);
        assertThat(promoted.get().getHoldUntil()).isEqualTo(TODAY.plusDays(3));
        verify(notificationService).createHoldReadyNotification(waiting, "LMS-COPY-1001", TODAY.plusDays(3));
    }
}
