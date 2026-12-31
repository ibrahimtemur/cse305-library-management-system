/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Read-only service computing exact database KPI totals for the librarian operational dashboard (LMS-015, ACT-S3-02).
 */
package edu.adu.lms.admin;

import edu.adu.lms.circulation.FineSummaryDto;
import edu.adu.lms.circulation.FineSummaryService;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.ReservationStatus;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    public static final int DUE_SOON_WINDOW_DAYS = 3;

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final FineSummaryService fineSummaryService;
    private final Clock clock;

    public DashboardService(
            BookRepository bookRepository,
            BookCopyRepository bookCopyRepository,
            MemberRepository memberRepository,
            LoanRepository loanRepository,
            ReservationRepository reservationRepository,
            FineSummaryService fineSummaryService,
            Clock clock
    ) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.fineSummaryService = fineSummaryService;
        this.clock = clock;
    }

    public DashboardKpiView loadKpis() {
        LocalDate today = LocalDate.now(clock);
        LocalDate dueSoonEnd = today.plusDays(DUE_SOON_WINDOW_DAYS);

        long totalBooks = bookRepository.count();
        long referenceOnlyBooks = bookRepository.countByReferenceOnlyTrue();
        long circulatingBooks = totalBooks - referenceOnlyBooks;

        long availableCopies = bookCopyRepository.countByStatus(BookCopyStatus.AVAILABLE);
        long loanedCopies = bookCopyRepository.countByStatus(BookCopyStatus.LOANED);
        long maintenanceCopies = bookCopyRepository.countByStatus(BookCopyStatus.MAINTENANCE);
        long lostCopies = bookCopyRepository.countByStatus(BookCopyStatus.LOST);
        long reservedCopies = bookCopyRepository.countByStatus(BookCopyStatus.RESERVED);
        long totalCopies = availableCopies + loanedCopies + maintenanceCopies + lostCopies + reservedCopies;

        long activeMembers = memberRepository.countByStatus(MemberStatus.ACTIVE);
        long suspendedMembers = memberRepository.countByStatus(MemberStatus.SUSPENDED);
        long totalMembers = activeMembers + suspendedMembers;

        List<Loan> activeLoanRows = loanRepository.findByStatus(LoanStatus.ACTIVE);
        long overdue = 0;
        long dueSoon = 0;
        long onTime = 0;
        for (Loan loan : activeLoanRows) {
            LocalDate due = loan.getDueDate();
            if (due.isBefore(today)) {
                overdue++;
            } else if (!due.isAfter(dueSoonEnd)) {
                dueSoon++;
            } else {
                onTime++;
            }
        }

        FineSummaryDto fineSummary = fineSummaryService.summarizeAll();

        long readyHolds = reservationRepository.countByStatus(ReservationStatus.READY);
        long waitingReservations = reservationRepository.countByStatus(ReservationStatus.WAITING);
        long openReservations = readyHolds + waitingReservations;

        return new DashboardKpiView(
                today,
                totalBooks,
                circulatingBooks,
                referenceOnlyBooks,
                totalCopies,
                availableCopies,
                loanedCopies,
                maintenanceCopies,
                lostCopies,
                reservedCopies,
                totalMembers,
                activeMembers,
                suspendedMembers,
                activeLoanRows.size(),
                overdue,
                dueSoon,
                onTime,
                fineSummary,
                openReservations,
                readyHolds,
                waitingReservations
        );
    }
}
