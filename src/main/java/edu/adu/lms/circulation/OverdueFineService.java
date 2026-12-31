/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Transactional service for overdue detection, batched-author ledger reads, shared FineSummaryService KPIs, and idempotent fine sync (LMS-009, ACT-S3-02, ACT-S3-03).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class OverdueFineService {

    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final BookRepository bookRepository;
    private final FineSummaryService fineSummaryService;
    private final NaturalIdGenerator idGenerator;
    private final Clock clock;

    public OverdueFineService(
            LoanRepository loanRepository,
            FineRepository fineRepository,
            BookRepository bookRepository,
            FineSummaryService fineSummaryService,
            NaturalIdGenerator idGenerator,
            Clock clock
    ) {
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.bookRepository = bookRepository;
        this.fineSummaryService = fineSummaryService;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    public FineAssessment preview(Loan loan) {
        return FineCalculator.assess(loan, LocalDate.now(clock));
    }

    public FineAssessment preview(Loan loan, LocalDate asOfDate) {
        return FineCalculator.assess(loan, asOfDate);
    }

    @Transactional(readOnly = true)
    public List<OverdueLoanView> listOverdueActive() {
        LocalDate today = LocalDate.now(clock);
        List<Fine> persistedFines = fineRepository.findAllWithDetails();
        List<Loan> overdueLoans = loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, today);
        Map<String, Fine> finesByLoanId = mapFinesByLoanId(persistedFines);
        Map<Long, List<String>> authorsByBookId = loadAuthorsByBookId(List.of(), overdueLoans);
        return buildActiveOverdueViews(today, overdueLoans, finesByLoanId, authorsByBookId);
    }

    @Transactional(readOnly = true)
    public FineLedgerView ledger(FineStatus filter) {
        LocalDate today = LocalDate.now(clock);
        List<Fine> persistedFines = fineRepository.findAllWithDetails();
        List<Loan> overdueLoans = loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, today);
        Map<String, Fine> finesByLoanId = mapFinesByLoanId(persistedFines);
        Map<Long, List<String>> authorsByBookId = loadAuthorsByBookId(persistedFines, overdueLoans);

        FineSummaryDto summary = fineSummaryService.summarize(today, persistedFines, overdueLoans);
        List<OverdueLoanView> activeOverdueLoans = buildActiveOverdueViews(today, overdueLoans, finesByLoanId, authorsByBookId);
        List<FineLedgerRow> rows = new ArrayList<>();

        for (Fine fine : persistedFines) {
            Loan loan = fine.getLoan();
            int displayDays = fine.getOverdueDays();
            BigDecimal displayAmount = fine.getAmount().setScale(2, RoundingMode.HALF_UP);
            boolean liveDrift = false;

            if (fine.getStatus() == FineStatus.UNPAID && loan.getStatus() == LoanStatus.ACTIVE) {
                FineAssessment live = FineCalculator.assess(loan, today);
                if (live.overdue()
                        && (live.overdueDays() != displayDays || live.amount().compareTo(displayAmount) != 0)) {
                    displayDays = live.overdueDays();
                    displayAmount = live.amount();
                    liveDrift = true;
                }
            }

            if (filter == null || fine.getStatus() == filter) {
                rows.add(toLedgerRow(fine, loan, displayDays, displayAmount, liveDrift, authorsByBookId));
            }
        }

        String activeFilter = filter == null ? "ALL" : filter.name();
        return new FineLedgerView(
                summary.asOfDate(),
                activeFilter,
                summary.activeOverdueCount(),
                summary.unpaidFineCount(),
                summary.paidFineCount(),
                summary.waivedFineCount(),
                summary.allFineCount(),
                summary.totalLiveUnpaidAmount(),
                summary.pendingSyncCount(),
                activeOverdueLoans,
                rows,
                summary.persistedUnpaidAmount(),
                summary.pendingSyncDelta()
        );
    }

    @Transactional
    public Optional<Fine> assess(Loan loan, LocalDate asOfDate) {
        FineAssessment assessment = FineCalculator.assess(loan, asOfDate);
        if (!assessment.overdue()) {
            return Optional.empty();
        }

        Optional<Fine> existingOpt = fineRepository.findByLoanLoanId(loan.getLoanId());
        if (existingOpt.isPresent()) {
            Fine existing = existingOpt.get();
            if (existing.getStatus() != FineStatus.UNPAID) {
                return Optional.of(existing);
            }
            existing.setOverdueDays(assessment.overdueDays());
            existing.setAmount(assessment.amount());
            existing.setCurrency(FineCalculator.CURRENCY);
            existing.setAssessedOn(assessment.effectiveEndDate());
            return Optional.of(fineRepository.saveAndFlush(existing));
        }

        String nextFineId = idGenerator.nextFineId();
        Fine created = new Fine(
                nextFineId,
                loan,
                null,
                assessment.overdueDays(),
                assessment.amount(),
                FineCalculator.CURRENCY,
                FineStatus.UNPAID,
                assessment.effectiveEndDate(),
                null
        );
        return Optional.of(fineRepository.saveAndFlush(created));
    }

    @Transactional
    public FineSyncResult syncActiveOverdue() {
        LocalDate today = LocalDate.now(clock);
        List<Loan> overdueActiveLoans = loanRepository.findOverdueLoansWithDetails(LoanStatus.ACTIVE, today);

        int created = 0;
        int updated = 0;
        int unchanged = 0;
        int skippedSettled = 0;

        for (Loan loan : overdueActiveLoans) {
            FineAssessment assessment = FineCalculator.assess(loan, today);
            if (!assessment.overdue()) {
                continue;
            }
            Optional<Fine> existingOpt = fineRepository.findByLoanLoanId(loan.getLoanId());
            if (existingOpt.isEmpty()) {
                assess(loan, today);
                created++;
                continue;
            }
            Fine existing = existingOpt.get();
            if (existing.getStatus() != FineStatus.UNPAID) {
                skippedSettled++;
                continue;
            }
            boolean differs = existing.getOverdueDays() != assessment.overdueDays()
                    || existing.getAmount().compareTo(assessment.amount()) != 0
                    || !assessment.effectiveEndDate().equals(existing.getAssessedOn());
            if (differs) {
                assess(loan, today);
                updated++;
            } else {
                unchanged++;
            }
        }

        return new FineSyncResult(created, updated, unchanged, skippedSettled);
    }

    private List<OverdueLoanView> buildActiveOverdueViews(
            LocalDate today,
            List<Loan> overdueLoans,
            Map<String, Fine> finesByLoanId,
            Map<Long, List<String>> authorsByBookId
    ) {
        List<OverdueLoanView> views = new ArrayList<>(overdueLoans.size());
        for (Loan loan : overdueLoans) {
            FineAssessment assessment = FineCalculator.assess(loan, today);
            Fine existing = finesByLoanId.get(loan.getLoanId());
            boolean syncNeeded = existing == null
                    || (existing.getStatus() == FineStatus.UNPAID
                    && (existing.getOverdueDays() != assessment.overdueDays()
                    || existing.getAmount().compareTo(assessment.amount()) != 0
                    || !assessment.effectiveEndDate().equals(existing.getAssessedOn())));

            Member member = loan.getMember();
            BookCopy copy = loan.getBookCopy();
            Book book = copy.getBook();
            views.add(new OverdueLoanView(
                    loan.getLoanId(),
                    member.getMemberId(),
                    member.getFirstName() + " " + member.getLastName(),
                    member.getMemberType(),
                    member.getStatus(),
                    book.getTitle(),
                    formatAuthors(book, authorsByBookId),
                    copy.getBarcode(),
                    loan.getDueDate(),
                    assessment.overdueDays(),
                    assessment.amount(),
                    assessment.currency(),
                    existing == null ? null : existing.getFineId(),
                    existing == null ? null : existing.getStatus(),
                    syncNeeded
            ));
        }
        return views;
    }

    private FineLedgerRow toLedgerRow(
            Fine fine,
            Loan loan,
            int displayDays,
            BigDecimal displayAmount,
            boolean liveDrift,
            Map<Long, List<String>> authorsByBookId
    ) {
        Member member = loan.getMember();
        BookCopy copy = loan.getBookCopy();
        Book book = copy.getBook();
        String settledByUsername = fine.getSettledBy() == null ? null : fine.getSettledBy().getUsername();
        return new FineLedgerRow(
                fine.getFineId(),
                loan.getLoanId(),
                loan.getStatus(),
                member.getMemberId(),
                member.getFirstName() + " " + member.getLastName(),
                member.getMemberType(),
                member.getStatus(),
                book.getTitle(),
                formatAuthors(book, authorsByBookId),
                copy.getBarcode(),
                loan.getDueDate(),
                displayDays,
                displayAmount,
                fine.getCurrency(),
                fine.getStatus(),
                fine.getAssessedOn(),
                fine.getSettledOn(),
                settledByUsername,
                liveDrift
        );
    }

    private Map<Long, List<String>> loadAuthorsByBookId(List<Fine> fines, List<Loan> overdueLoans) {
        Set<Long> bookIds = new LinkedHashSet<>();
        for (Fine fine : fines) {
            if (fine.getLoan() != null && fine.getLoan().getBookCopy() != null && fine.getLoan().getBookCopy().getBook() != null) {
                Long id = fine.getLoan().getBookCopy().getBook().getId();
                if (id != null) {
                    bookIds.add(id);
                }
            }
        }
        for (Loan loan : overdueLoans) {
            if (loan.getBookCopy() != null && loan.getBookCopy().getBook() != null) {
                Long id = loan.getBookCopy().getBook().getId();
                if (id != null) {
                    bookIds.add(id);
                }
            }
        }
        Map<Long, List<String>> map = new HashMap<>();
        if (bookIds.isEmpty()) {
            return map;
        }
        for (Book book : bookRepository.findAllByIdInWithAuthors(new ArrayList<>(bookIds))) {
            map.put(book.getId(), book.getAuthors() == null ? List.of() : List.copyOf(book.getAuthors()));
        }
        return map;
    }

    private Map<String, Fine> mapFinesByLoanId(List<Fine> fines) {
        Map<String, Fine> map = new HashMap<>(fines.size());
        for (Fine fine : fines) {
            map.put(fine.getLoan().getLoanId(), fine);
        }
        return map;
    }

    private String formatAuthors(Book book, Map<Long, List<String>> authorsByBookId) {
        List<String> authors = book.getId() != null && authorsByBookId.containsKey(book.getId())
                ? authorsByBookId.get(book.getId())
                : book.getAuthors();
        if (authors == null || authors.isEmpty()) {
            return "Unknown Author";
        }
        return String.join(", ", authors);
    }
}
