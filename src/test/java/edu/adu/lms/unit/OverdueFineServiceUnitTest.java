/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for OverdueFineService idempotent sync, author batching, and assess logic (LMS-009, ACT-S3-03).
 */
package edu.adu.lms.unit;

import edu.adu.lms.circulation.FineSummaryDto;
import edu.adu.lms.circulation.FineSummaryService;
import edu.adu.lms.circulation.FineSyncResult;
import edu.adu.lms.circulation.NaturalIdGenerator;
import edu.adu.lms.circulation.OverdueFineService;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OverdueFineServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock private LoanRepository loanRepository;
    @Mock private FineRepository fineRepository;
    @Mock private BookRepository bookRepository;
    @Mock private FineSummaryService fineSummaryService;
    @Mock private NaturalIdGenerator idGenerator;

    private OverdueFineService service;
    private Member member;
    private BookCopy copy;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new OverdueFineService(loanRepository, fineRepository, bookRepository, fineSummaryService, idGenerator, clock);
        member = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        Book book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        ReflectionTestUtils.setField(book, "id", 1L);
        copy = new BookCopy("LMS-COPY-1001", book, BookCopyStatus.LOANED);
    }

    @Test
    @DisplayName("assess returns empty on time, creates UNPAID fine when overdue, preserves settled fines")
    void assessLifecycle() {
        Loan onTime = new Loan("L1", member, copy, TODAY.minusDays(20), TODAY, null, LoanStatus.ACTIVE, 0, null, null, null);
        assertThat(service.assess(onTime, TODAY)).isEmpty();

        Loan late = new Loan("L2", member, copy, TODAY.minusDays(34), TODAY.minusDays(4), null, LoanStatus.ACTIVE, 0, null, null, null);
        when(fineRepository.findByLoanLoanId("L2")).thenReturn(Optional.empty());
        when(idGenerator.nextFineId()).thenReturn("FINE-0100");
        when(fineRepository.saveAndFlush(any(Fine.class))).thenAnswer(i -> i.getArgument(0));

        Fine created = service.assess(late, TODAY).orElseThrow();
        assertThat(created.getFineId()).isEqualTo("FINE-0100");
        assertThat(created.getAmount()).isEqualByComparingTo("1.00");

        Fine paid = new Fine("FINE-0101", late, null, 2, new BigDecimal("0.50"), "TRY", FineStatus.PAID, TODAY.minusDays(2), TODAY.minusDays(1));
        when(fineRepository.findByLoanLoanId("L2")).thenReturn(Optional.of(paid));
        assertThat(service.assess(late, TODAY).orElseThrow().getStatus()).isEqualTo(FineStatus.PAID);
    }

    @Test
    @DisplayName("syncActiveOverdue tallies created, updated, unchanged, and skippedSettled accurately")
    void syncCountsAllBranches() {
        Loan lNew = new Loan("L1", member, copy, TODAY.minusDays(32), TODAY.minusDays(2), null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan lUpd = new Loan("L2", member, copy, TODAY.minusDays(35), TODAY.minusDays(5), null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan lSame = new Loan("L3", member, copy, TODAY.minusDays(33), TODAY.minusDays(3), null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan lPaid = new Loan("L4", member, copy, TODAY.minusDays(34), TODAY.minusDays(4), null, LoanStatus.ACTIVE, 0, null, null, null);

        Fine fUpd = new Fine("F2", lUpd, null, 2, new BigDecimal("0.50"), "TRY", FineStatus.UNPAID, TODAY.minusDays(3), null);
        Fine fSame = new Fine("F3", lSame, null, 3, new BigDecimal("0.75"), "TRY", FineStatus.UNPAID, TODAY, null);
        Fine fPaid = new Fine("F4", lPaid, null, 4, new BigDecimal("1.00"), "TRY", FineStatus.PAID, TODAY, TODAY);

        when(loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, TODAY)).thenReturn(List.of(lNew, lUpd, lSame, lPaid));
        when(fineRepository.findByLoanLoanId("L1")).thenReturn(Optional.empty());
        when(fineRepository.findByLoanLoanId("L2")).thenReturn(Optional.of(fUpd));
        when(fineRepository.findByLoanLoanId("L3")).thenReturn(Optional.of(fSame));
        when(fineRepository.findByLoanLoanId("L4")).thenReturn(Optional.of(fPaid));
        when(idGenerator.nextFineId()).thenReturn("FINE-0200");
        when(fineRepository.saveAndFlush(any(Fine.class))).thenAnswer(i -> i.getArgument(0));

        FineSyncResult sync = service.syncActiveOverdue();
        assertThat(sync.created()).isEqualTo(1);
        assertThat(sync.updated()).isEqualTo(1);
        assertThat(sync.unchanged()).isEqualTo(1);
        assertThat(sync.skippedSettled()).isEqualTo(1);
    }

    @Test
    @DisplayName("ledger delegates summary KPIs to FineSummaryService and batches Book.authors lookup once (ACT-S3-03)")
    void ledgerUsesFineSummaryService() {
        Loan l1 = new Loan("L1", member, copy, TODAY.minusDays(35), TODAY.minusDays(5), null, LoanStatus.ACTIVE, 0, null, null, null);
        when(fineRepository.findAllWithDetails()).thenReturn(List.of());
        when(loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, TODAY)).thenReturn(List.of(l1));
        when(fineSummaryService.summarize(TODAY, List.of(), List.of(l1))).thenReturn(
                new FineSummaryDto(TODAY, 1, 0, 0, 0, 0, BigDecimal.ZERO, new BigDecimal("1.25"), new BigDecimal("1.25"), 1));
        var view = service.ledger(FineStatus.UNPAID);
        assertThat(view.activeFilter()).isEqualTo("UNPAID");
        assertThat(view.totalUnpaidAmount()).isEqualByComparingTo("1.25");
        verify(bookRepository, times(1)).findAllByIdInWithAuthors(any());
    }
}
