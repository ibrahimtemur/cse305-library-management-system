/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for CheckoutService eligibility evaluation and atomic loan creation (LMS-007, LMS-017).
 */
package edu.adu.lms.unit;

import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.circulation.CheckoutRejectedException;
import edu.adu.lms.circulation.CheckoutResult;
import edu.adu.lms.circulation.CheckoutService;
import edu.adu.lms.circulation.CheckoutViolationCode;
import edu.adu.lms.circulation.EligibilityReport;
import edu.adu.lms.circulation.NaturalIdGenerator;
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
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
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
class CheckoutServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock private MemberRepository memberRepository;
    @Mock private BookRepository bookRepository;
    @Mock private BookCopyRepository bookCopyRepository;
    @Mock private LoanRepository loanRepository;
    @Mock private FineRepository fineRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private MemberCirculationGuard memberCirculationGuard;
    @Mock private CopyLifecycleService copyLifecycleService;
    @Mock private ReservationService reservationService;
    @Mock private ReservationExpiryService reservationExpiryService;
    @Mock private NaturalIdGenerator idGenerator;

    private CheckoutService service;
    private Member member;
    private Book book;
    private BookCopy copy;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new CheckoutService(memberRepository, bookRepository, bookCopyRepository, loanRepository, fineRepository,
                reservationRepository, memberCirculationGuard, copyLifecycleService,
                reservationService, reservationExpiryService, idGenerator, clock);
        member = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        copy = new BookCopy("LMS-COPY-1001", book, BookCopyStatus.AVAILABLE);
    }

    @Test
    @DisplayName("evaluate reports eligible=true when member and copy satisfy all rules")
    void evaluateEligible() {
        when(memberRepository.findByMemberIdIgnoreCase("SYN-STU-0001")).thenReturn(Optional.of(member));
        when(memberCirculationGuard.canBorrow(MemberStatus.ACTIVE)).thenReturn(true);
        when(loanRepository.countByMemberMemberIdAndStatus("SYN-STU-0001", LoanStatus.ACTIVE)).thenReturn(1L);
        when(loanRepository.countByMemberMemberIdAndStatusAndDueDateBefore("SYN-STU-0001", LoanStatus.ACTIVE, TODAY)).thenReturn(0L);
        when(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-0001", FineStatus.UNPAID)).thenReturn(List.of());
        when(bookCopyRepository.findByBarcode("LMS-COPY-1001")).thenReturn(Optional.of(copy));
        when(loanRepository.existsByBookCopyBarcodeAndStatus("LMS-COPY-1001", LoanStatus.ACTIVE)).thenReturn(false);
        when(loanRepository.findLatestRenewedReturnDate("SYN-STU-0001", book.getIsbn13(), LoanStatus.RETURNED)).thenReturn(Optional.empty());

        EligibilityReport report = service.evaluate("syn-stu-0001", "lms-copy-1001");
        assertThat(report.isEligible()).isTrue();
        assertThat(report.getDueDate()).isEqualTo(TODAY.plusDays(30));
    }

    @Test
    @DisplayName("evaluate accumulates multiple violations: suspended, overdue, unpaid fine, quota, referenceOnly, cooldown")
    void evaluateAccumulatesViolations() {
        member.setStatus(MemberStatus.SUSPENDED);
        book.setReferenceOnly(true);
        Loan l = new Loan("L1", member, copy, TODAY.minusDays(40), TODAY.minusDays(10), null, LoanStatus.ACTIVE, 0, null, null, null);
        Fine f = new Fine("F1", l, null, 2, new BigDecimal("0.50"), "TRY", FineStatus.UNPAID, TODAY, null);

        when(memberRepository.findByMemberIdIgnoreCase("SYN-STU-0001")).thenReturn(Optional.of(member));
        when(memberCirculationGuard.canBorrow(MemberStatus.SUSPENDED)).thenReturn(false);
        when(loanRepository.countByMemberMemberIdAndStatus("SYN-STU-0001", LoanStatus.ACTIVE)).thenReturn(3L);
        when(loanRepository.countByMemberMemberIdAndStatusAndDueDateBefore("SYN-STU-0001", LoanStatus.ACTIVE, TODAY)).thenReturn(1L);
        when(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-0001", FineStatus.UNPAID)).thenReturn(List.of(f));
        when(bookCopyRepository.findByBarcode("LMS-COPY-1001")).thenReturn(Optional.of(copy));
        when(loanRepository.existsByBookCopyBarcodeAndStatus("LMS-COPY-1001", LoanStatus.ACTIVE)).thenReturn(false);
        when(loanRepository.findLatestRenewedReturnDate("SYN-STU-0001", book.getIsbn13(), LoanStatus.RETURNED))
                .thenReturn(Optional.of(TODAY.minusDays(10)));

        EligibilityReport report = service.evaluate("SYN-STU-0001", "LMS-COPY-1001");
        assertThat(report.isEligible()).isFalse();
        assertThat(report.hasViolation(CheckoutViolationCode.MEMBER_SUSPENDED)).isTrue();
        assertThat(report.hasViolation(CheckoutViolationCode.OVERDUE_LOAN)).isTrue();
        assertThat(report.hasViolation(CheckoutViolationCode.UNPAID_FINE)).isTrue();
        assertThat(report.hasViolation(CheckoutViolationCode.QUOTA_EXCEEDED)).isTrue();
        assertThat(report.hasViolation(CheckoutViolationCode.REFERENCE_ONLY)).isTrue();
        assertThat(report.hasViolation(CheckoutViolationCode.COOLDOWN_ACTIVE)).isTrue();
    }

    @Test
    @DisplayName("checkout creates LOAN, transitions copy to LOANED, and expires stale holds first")
    void checkoutCreatesLoan() {
        when(memberRepository.findByMemberIdIgnoreCase("SYN-STU-0001")).thenReturn(Optional.of(member));
        when(memberCirculationGuard.canBorrow(MemberStatus.ACTIVE)).thenReturn(true);
        when(loanRepository.countByMemberMemberIdAndStatus("SYN-STU-0001", LoanStatus.ACTIVE)).thenReturn(0L);
        when(loanRepository.countByMemberMemberIdAndStatusAndDueDateBefore("SYN-STU-0001", LoanStatus.ACTIVE, TODAY)).thenReturn(0L);
        when(fineRepository.findByLoanMemberMemberIdAndStatus("SYN-STU-0001", FineStatus.UNPAID)).thenReturn(List.of());
        when(bookCopyRepository.findByBarcode("LMS-COPY-1001")).thenReturn(Optional.of(copy));
        when(loanRepository.existsByBookCopyBarcodeAndStatus("LMS-COPY-1001", LoanStatus.ACTIVE)).thenReturn(false);
        when(loanRepository.findLatestRenewedReturnDate("SYN-STU-0001", book.getIsbn13(), LoanStatus.RETURNED)).thenReturn(Optional.empty());
        when(idGenerator.nextLoanId()).thenReturn("LOAN-0200");
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(i -> i.getArgument(0));
        when(copyLifecycleService.changeStatus("LMS-COPY-1001", BookCopyStatus.LOANED)).thenReturn(copy);

        CheckoutResult result = service.checkout("SYN-STU-0001", "LMS-COPY-1001");
        verify(reservationExpiryService).expireOverdueHolds();
        assertThat(result.loanId()).isEqualTo("LOAN-0200");
    }

    @Test
    @DisplayName("checkout throws CheckoutRejectedException when member or copy is missing")
    void checkoutRejectsMissing() {
        when(memberRepository.findByMemberIdIgnoreCase("NO-MEM")).thenReturn(Optional.empty());
        when(bookCopyRepository.findByBarcode("NO-COPY")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.checkout("NO-MEM", "NO-COPY"))
                .isInstanceOf(CheckoutRejectedException.class);
    }
}
