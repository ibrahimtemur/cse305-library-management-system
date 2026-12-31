/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for LoanRenewalService covering BR-004, BR-005, BR-011, and IDOR checks (LMS-014).
 */
package edu.adu.lms.unit;

import edu.adu.lms.circulation.LoanRenewalRejectedException;
import edu.adu.lms.circulation.LoanRenewalResult;
import edu.adu.lms.circulation.LoanRenewalService;
import edu.adu.lms.circulation.ReservationExpiryService;
import edu.adu.lms.circulation.ReservationService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.ReservationRepository;
import edu.adu.lms.security.MemberCirculationGuard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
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
class LoanRenewalServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock private LoanRepository loanRepository;
    @Mock private BookRepository bookRepository;
    @Mock private FineRepository fineRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private ReservationExpiryService reservationExpiryService;
    @Mock private MemberCirculationGuard memberCirculationGuard;

    private LoanRenewalService service;
    private Member member;
    private Book book;
    private BookCopy copy;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new LoanRenewalService(loanRepository, bookRepository, fineRepository,
                reservationRepository, reservationExpiryService, memberCirculationGuard, clock);
        member = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        copy = new BookCopy("LMS-COPY-1001", book, BookCopyStatus.LOANED);
    }

    @Test
    @DisplayName("renewForMember expires holds first, extends dueDate to checkout+60, and saves")
    void renewSuccess() {
        LocalDate checkout = TODAY.minusDays(10);
        Loan loan = new Loan("LOAN-1", member, copy, checkout, checkout.plusDays(30), null, LoanStatus.ACTIVE, 0, null, null, null);
        when(loanRepository.findBookIsbn13ByLoanId("LOAN-1")).thenReturn(Optional.of(book.getIsbn13()));
        when(loanRepository.findByLoanIdWithDetails("LOAN-1")).thenReturn(Optional.of(loan));
        when(memberCirculationGuard.canRenew(MemberStatus.ACTIVE)).thenReturn(true);
        when(loanRepository.existsByMemberMemberIdAndStatusAndDueDateBefore("SYN-STU-0001", LoanStatus.ACTIVE, TODAY)).thenReturn(false);
        when(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-0001", FineStatus.UNPAID)).thenReturn(List.of());
        when(reservationRepository.existsByBookIsbn13AndStatusIn(book.getIsbn13(), ReservationService.OPEN_STATUSES)).thenReturn(false);
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(i -> i.getArgument(0));

        LoanRenewalResult res = service.renewForMember("LOAN-1", "SYN-STU-0001");
        verify(reservationExpiryService).expireOverdueHolds();
        verify(bookRepository).findByIsbn13ForUpdate(book.getIsbn13());
        assertThat(res.newDueDate()).isEqualTo(checkout.plusDays(60));
        assertThat(res.renewalCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("renewForMember enforces IDOR check with AccessDeniedException")
    void idorDenied() {
        Loan loan = new Loan("LOAN-1", member, copy, TODAY.minusDays(10), TODAY.plusDays(20), null, LoanStatus.ACTIVE, 0, null, null, null);
        when(loanRepository.findBookIsbn13ByLoanId("LOAN-1")).thenReturn(Optional.of(book.getIsbn13()));
        when(loanRepository.findByLoanIdWithDetails("LOAN-1")).thenReturn(Optional.of(loan));
        assertThatThrownBy(() -> service.renewForMember("LOAN-1", "SYN-STU-0002"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("renewForDesk rejects missing, closed, already renewed, and overdue loans")
    void basicRejections() {
        assertThatThrownBy(() -> service.renewForDesk(" "))
                .isInstanceOf(LoanRenewalRejectedException.class).extracting("code").isEqualTo("LOAN_NOT_FOUND");

        Loan closed = new Loan("L-C", member, copy, TODAY.minusDays(10), TODAY.plusDays(20), TODAY, LoanStatus.RETURNED, 0, null, null, null);
        when(loanRepository.findBookIsbn13ByLoanId("L-C")).thenReturn(Optional.of(book.getIsbn13()));
        when(loanRepository.findByLoanIdWithDetails("L-C")).thenReturn(Optional.of(closed));
        assertThatThrownBy(() -> service.renewForDesk("L-C"))
                .isInstanceOf(LoanRenewalRejectedException.class).extracting("code").isEqualTo("LOAN_NOT_ACTIVE");

        Loan already = new Loan("L-R", member, copy, TODAY.minusDays(10), TODAY.plusDays(50), null, LoanStatus.ACTIVE, 1, TODAY.minusDays(2), null, null);
        when(loanRepository.findBookIsbn13ByLoanId("L-R")).thenReturn(Optional.of(book.getIsbn13()));
        when(loanRepository.findByLoanIdWithDetails("L-R")).thenReturn(Optional.of(already));
        assertThatThrownBy(() -> service.renewForDesk("L-R"))
                .isInstanceOf(LoanRenewalRejectedException.class).extracting("code").isEqualTo("MAX_RENEWALS_REACHED");

        Loan overdue = new Loan("L-O", member, copy, TODAY.minusDays(31), TODAY.minusDays(1), null, LoanStatus.ACTIVE, 0, null, null, null);
        when(loanRepository.findBookIsbn13ByLoanId("L-O")).thenReturn(Optional.of(book.getIsbn13()));
        when(loanRepository.findByLoanIdWithDetails("L-O")).thenReturn(Optional.of(overdue));
        assertThatThrownBy(() -> service.renewForDesk("L-O"))
                .isInstanceOf(LoanRenewalRejectedException.class).extracting("code").isEqualTo("LOAN_OVERDUE");
    }

    @Test
    @DisplayName("renewForDesk rejects suspended, other overdue, unpaid fine, and open reservation")
    void policyRejections() {
        Loan loan = new Loan("LOAN-1", member, copy, TODAY.minusDays(10), TODAY.plusDays(20), null, LoanStatus.ACTIVE, 0, null, null, null);
        when(loanRepository.findBookIsbn13ByLoanId("LOAN-1")).thenReturn(Optional.of(book.getIsbn13()));
        when(loanRepository.findByLoanIdWithDetails("LOAN-1")).thenReturn(Optional.of(loan));
        when(memberCirculationGuard.canRenew(MemberStatus.ACTIVE)).thenReturn(false);
        assertThatThrownBy(() -> service.renewForDesk("LOAN-1"))
                .isInstanceOf(LoanRenewalRejectedException.class).extracting("code").isEqualTo("MEMBER_SUSPENDED");

        when(memberCirculationGuard.canRenew(MemberStatus.ACTIVE)).thenReturn(true);
        when(loanRepository.existsByMemberMemberIdAndStatusAndDueDateBefore("SYN-STU-0001", LoanStatus.ACTIVE, TODAY)).thenReturn(true);
        assertThatThrownBy(() -> service.renewForDesk("LOAN-1"))
                .isInstanceOf(LoanRenewalRejectedException.class).extracting("code").isEqualTo("OTHER_OVERDUE_LOAN");

        when(loanRepository.existsByMemberMemberIdAndStatusAndDueDateBefore("SYN-STU-0001", LoanStatus.ACTIVE, TODAY)).thenReturn(false);
        Fine unpaid = new Fine("F1", loan, null, 2, new BigDecimal("0.50"), "TRY", FineStatus.UNPAID, TODAY, null);
        when(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-0001", FineStatus.UNPAID)).thenReturn(List.of(unpaid));
        assertThatThrownBy(() -> service.renewForDesk("LOAN-1"))
                .isInstanceOf(LoanRenewalRejectedException.class).extracting("code").isEqualTo("UNPAID_FINE");

        when(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-0001", FineStatus.UNPAID)).thenReturn(List.of());
        when(reservationRepository.existsByBookIsbn13AndStatusIn(book.getIsbn13(), ReservationService.OPEN_STATUSES)).thenReturn(true);
        assertThatThrownBy(() -> service.renewForDesk("LOAN-1"))
                .isInstanceOf(LoanRenewalRejectedException.class).extracting("code").isEqualTo("BOOK_RESERVED");
    }
}
