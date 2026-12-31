/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for FineSummaryService calculations and edge cases (ACT-S3-02).
 */
package edu.adu.lms.unit;

import edu.adu.lms.circulation.FineSummaryDto;
import edu.adu.lms.circulation.FineSummaryService;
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
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FineSummaryServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock
    private FineRepository fineRepository;
    @Mock
    private LoanRepository loanRepository;

    private FineSummaryService service;
    private Member member;
    private BookCopy copy;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new FineSummaryService(fineRepository, loanRepository, clock);
        member = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        Book book = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        copy = new BookCopy("LMS-COPY-1001", book, BookCopyStatus.LOANED);
    }

    @Test
    @DisplayName("summarize returns zeros when lists are empty")
    void emptyListsReturnZeros() {
        FineSummaryDto dto = service.summarize(TODAY, List.of(), List.of());
        assertThat(dto.allFineCount()).isZero();
        assertThat(dto.persistedUnpaidAmount()).isEqualByComparingTo("0.00");
        assertThat(dto.pendingSyncDelta()).isEqualByComparingTo("0.00");
        assertThat(dto.totalLiveUnpaidAmount()).isEqualByComparingTo("0.00");
        assertThat(dto.pendingSyncCount()).isZero();
    }

    @Test
    @DisplayName("summarize separates stale UNPAID, unsynced overdue, PAID, and WAIVED cleanly")
    void separatesPersistedAndDelta() {
        Loan l1 = new Loan("LOAN-1", member, copy, TODAY.minusDays(40), TODAY.minusDays(10), null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan l2 = new Loan("LOAN-2", member, copy, TODAY.minusDays(34), TODAY.minusDays(4), null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan l3 = new Loan("LOAN-3", member, copy, TODAY.minusDays(40), TODAY.minusDays(20), TODAY.minusDays(18), LoanStatus.RETURNED, 0, null, null, null);
        Fine f1 = new Fine("FINE-1", l1, null, 2, new BigDecimal("0.50"), "TRY", FineStatus.UNPAID, TODAY.minusDays(8), null);
        Fine f2 = new Fine("FINE-2", l3, null, 2, new BigDecimal("0.50"), "TRY", FineStatus.PAID, TODAY.minusDays(18), TODAY.minusDays(17));
        Fine f3 = new Fine("FINE-3", l3, null, 1, new BigDecimal("0.25"), "TRY", FineStatus.WAIVED, TODAY.minusDays(18), TODAY.minusDays(17));

        FineSummaryDto dto = service.summarize(TODAY, List.of(f1, f2, f3), List.of(l1, l2));
        assertThat(dto.unpaidFineCount()).isEqualTo(1);
        assertThat(dto.paidFineCount()).isEqualTo(1);
        assertThat(dto.waivedFineCount()).isEqualTo(1);
        assertThat(dto.persistedUnpaidAmount()).isEqualByComparingTo("0.50");
        assertThat(dto.pendingSyncDelta()).isEqualByComparingTo("3.00");
        assertThat(dto.totalLiveUnpaidAmount()).isEqualByComparingTo("3.50");
        assertThat(dto.pendingSyncCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("summarizeAll queries repositories using Clock date")
    void summarizeAllDelegates() {
        when(fineRepository.findAllWithDetails()).thenReturn(List.of());
        when(loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, TODAY)).thenReturn(List.of());
        assertThat(service.summarizeAll().asOfDate()).isEqualTo(TODAY);
    }

    @Test
    @DisplayName("summarizeForMember filters only ACTIVE overdue loans for member")
    void summarizeForMemberFiltersActiveOverdue() {
        Loan onTime = new Loan("L1", member, copy, TODAY.minusDays(5), TODAY, null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan overdue = new Loan("L2", member, copy, TODAY.minusDays(32), TODAY.minusDays(2), null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan returned = new Loan("L3", member, copy, TODAY.minusDays(40), TODAY.minusDays(10), TODAY.minusDays(5), LoanStatus.RETURNED, 0, null, null, null);
        when(fineRepository.findByMemberIdWithDetails("SYN-STU-0001")).thenReturn(List.of());
        when(loanRepository.findByMemberIdWithDetails("SYN-STU-0001")).thenReturn(List.of(onTime, overdue, returned));

        FineSummaryDto dto = service.summarizeForMember("SYN-STU-0001");
        assertThat(dto.activeOverdueCount()).isEqualTo(1);
        assertThat(dto.pendingSyncDelta()).isEqualByComparingTo("0.50");
    }
}
