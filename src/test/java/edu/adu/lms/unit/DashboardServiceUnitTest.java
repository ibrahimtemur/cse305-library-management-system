/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for DashboardService KPI aggregations across all copy/loan/member/reservation states (LMS-015).
 */
package edu.adu.lms.unit;

import edu.adu.lms.admin.DashboardKpiView;
import edu.adu.lms.admin.DashboardService;
import edu.adu.lms.circulation.FineSummaryDto;
import edu.adu.lms.circulation.FineSummaryService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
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
class DashboardServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock private BookRepository bookRepository;
    @Mock private BookCopyRepository bookCopyRepository;
    @Mock private MemberRepository memberRepository;
    @Mock private LoanRepository loanRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private FineSummaryService fineSummaryService;

    private DashboardService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new DashboardService(bookRepository, bookCopyRepository, memberRepository,
                loanRepository, reservationRepository, fineSummaryService, clock);
    }

    @Test
    @DisplayName("loadKpis classifies overdue (<today), due-soon ([today, today+3]), and on-time (>today+3) boundaries")
    void loadKpisComputesBoundaries() {
        Member m = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        Book b = new Book("9780132350884", "Clean Code", null, List.of("Martin"), "P", 2008, "CS", List.of(), 400, null, null, null, false);
        BookCopy c = new BookCopy("LMS-COPY-1001", b, BookCopyStatus.LOANED);

        Loan overdue = new Loan("L1", m, c, TODAY.minusDays(31), TODAY.minusDays(1), null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan dueToday = new Loan("L2", m, c, TODAY.minusDays(30), TODAY, null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan dueDay3 = new Loan("L3", m, c, TODAY.minusDays(27), TODAY.plusDays(3), null, LoanStatus.ACTIVE, 0, null, null, null);
        Loan onTime = new Loan("L4", m, c, TODAY.minusDays(26), TODAY.plusDays(4), null, LoanStatus.ACTIVE, 0, null, null, null);

        when(bookRepository.count()).thenReturn(782L);
        when(bookRepository.countByReferenceOnlyTrue()).thenReturn(3L);
        when(bookCopyRepository.countByStatus(BookCopyStatus.AVAILABLE)).thenReturn(1624L);
        when(bookCopyRepository.countByStatus(BookCopyStatus.LOANED)).thenReturn(59L);
        when(bookCopyRepository.countByStatus(BookCopyStatus.MAINTENANCE)).thenReturn(15L);
        when(bookCopyRepository.countByStatus(BookCopyStatus.LOST)).thenReturn(5L);
        when(bookCopyRepository.countByStatus(BookCopyStatus.RESERVED)).thenReturn(3L);
        when(memberRepository.countByStatus(MemberStatus.ACTIVE)).thenReturn(55L);
        when(memberRepository.countByStatus(MemberStatus.SUSPENDED)).thenReturn(5L);
        when(loanRepository.findByStatus(LoanStatus.ACTIVE)).thenReturn(List.of(overdue, dueToday, dueDay3, onTime));
        when(fineSummaryService.summarizeAll()).thenReturn(new FineSummaryDto(
                TODAY, 1, 26, 16, 5, 47, new BigDecimal("187.50"), BigDecimal.ZERO, new BigDecimal("187.50"), 0));
        when(reservationRepository.countByStatus(ReservationStatus.READY)).thenReturn(3L);
        when(reservationRepository.countByStatus(ReservationStatus.WAITING)).thenReturn(19L);

        DashboardKpiView kpis = service.loadKpis();
        assertThat(kpis.circulatingBooks()).isEqualTo(779L);
        assertThat(kpis.totalCopies()).isEqualTo(1706L);
        assertThat(kpis.totalMembers()).isEqualTo(60L);
        assertThat(kpis.activeLoans()).isEqualTo(4L);
        assertThat(kpis.overdueActiveLoans()).isEqualTo(1L);
        assertThat(kpis.dueSoonLoans()).isEqualTo(2L);
        assertThat(kpis.onTimeLoans()).isEqualTo(1L);
        assertThat(kpis.openReservations()).isEqualTo(22L);
    }
}
