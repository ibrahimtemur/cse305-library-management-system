/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Transactional service settling UNPAID fines on closed (RETURNED/LOST) loans as PAID or WAIVED (LMS-011, BR-010, BR-011).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.Fine;
import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;

@Service
public class FineSettlementService {

    private final FineRepository fineRepository;
    private final LoanRepository loanRepository;
    private final LibrarianRepository librarianRepository;
    private final Clock clock;

    public FineSettlementService(
            FineRepository fineRepository,
            LoanRepository loanRepository,
            LibrarianRepository librarianRepository,
            Clock clock
    ) {
        this.fineRepository = fineRepository;
        this.loanRepository = loanRepository;
        this.librarianRepository = librarianRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public FineDetailView loadDetail(String fineId) {
        if (fineId == null || fineId.isBlank()) {
            throw new FineSettlementRejectedException("FINE_NOT_FOUND", "Fine ID must not be empty.");
        }
        LocalDate today = LocalDate.now(clock);
        Fine fine = fineRepository.findByFineIdWithDetails(fineId.trim())
                .orElseThrow(() -> new FineSettlementRejectedException(
                        "FINE_NOT_FOUND", "Fine '" + fineId.trim() + "' was not found."));
        Loan loan = fine.getLoan();
        Member member = loan.getMember();
        Book book = loan.getBookCopy().getBook();

        String blockedReason = null;
        if (fine.getStatus() != FineStatus.UNPAID) {
            blockedReason = "Fine is already settled as " + fine.getStatus().name() + ".";
        } else if (loan.getStatus() == LoanStatus.ACTIVE) {
            blockedReason = "Fine cannot be settled while loan " + loan.getLoanId()
                    + " is still ACTIVE. Return the copy first (BR-010).";
        }

        long remainingUnpaid = fineRepository
                .findByLoanMemberMemberIdAndStatus(member.getMemberId(), FineStatus.UNPAID)
                .size();
        long activeOverdue = loanRepository
                .countByMemberMemberIdAndStatusAndDueDateBefore(member.getMemberId(), LoanStatus.ACTIVE, today);

        LocalDate closedDate = loan.getReturnDate() != null
                ? loan.getReturnDate()
                : loan.getLostReportedOn();

        return new FineDetailView(
                fine.getFineId(),
                loan.getLoanId(),
                loan.getStatus(),
                member.getId(),
                member.getMemberId(),
                member.getFirstName() + " " + member.getLastName(),
                member.getMemberType(),
                member.getStatus(),
                book.getTitle(),
                book.getIsbn13(),
                loan.getBookCopy().getBarcode(),
                loan.getCheckoutDate(),
                loan.getDueDate(),
                closedDate,
                fine.getOverdueDays() == null ? 0 : fine.getOverdueDays(),
                scale(fine.getAmount()),
                fine.getCurrency() == null ? FineCalculator.CURRENCY : fine.getCurrency(),
                fine.getStatus(),
                fine.getAssessedOn(),
                fine.getSettledOn(),
                fine.getSettledBy() == null ? null : fine.getSettledBy().getUsername(),
                blockedReason == null,
                blockedReason,
                remainingUnpaid,
                activeOverdue
        );
    }

    @Transactional
    public FineSettlementResult payFine(String fineId, String librarianUsername) {
        return settle(fineId, librarianUsername, FineStatus.PAID);
    }

    @Transactional
    public FineSettlementResult waiveFine(String fineId, String librarianUsername) {
        return settle(fineId, librarianUsername, FineStatus.WAIVED);
    }

    private FineSettlementResult settle(String fineId, String librarianUsername, FineStatus targetStatus) {
        if (fineId == null || fineId.isBlank()) {
            throw new FineSettlementRejectedException("FINE_NOT_FOUND", "Fine ID must not be empty.");
        }
        String normalizedFineId = fineId.trim();
        String normalizedUsername = librarianUsername == null ? "" : librarianUsername.trim();

        Fine fine = fineRepository.findByFineIdWithDetails(normalizedFineId)
                .orElseThrow(() -> new FineSettlementRejectedException(
                        "FINE_NOT_FOUND", "Fine '" + normalizedFineId + "' was not found."));

        if (fine.getStatus() != FineStatus.UNPAID) {
            throw new FineSettlementRejectedException(
                    "ALREADY_SETTLED",
                    "Fine '" + fine.getFineId() + "' is already " + fine.getStatus().name() + " and cannot be modified.");
        }

        Loan loan = fine.getLoan();
        if (loan.getStatus() == LoanStatus.ACTIVE) {
            throw new FineSettlementRejectedException(
                    "LOAN_STILL_ACTIVE",
                    "Cannot settle fine '" + fine.getFineId() + "' while loan '"
                            + loan.getLoanId() + "' is still ACTIVE (BR-010).");
        }

        Librarian librarian = librarianRepository.findByUsernameIgnoreCase(normalizedUsername)
                .orElseThrow(() -> new FineSettlementRejectedException(
                        "LIBRARIAN_NOT_FOUND", "Librarian '" + normalizedUsername + "' was not found."));

        LocalDate today = LocalDate.now(clock);
        fine.setStatus(targetStatus);
        fine.setSettledOn(today);
        fine.setSettledBy(librarian);
        fineRepository.saveAndFlush(fine);

        Member member = loan.getMember();
        long remainingUnpaid = fineRepository
                .findByLoanMemberMemberIdAndStatus(member.getMemberId(), FineStatus.UNPAID)
                .size();
        boolean hasOverdueActive = loanRepository
                .existsByMemberMemberIdAndStatusAndDueDateBefore(member.getMemberId(), LoanStatus.ACTIVE, today);
        boolean unblocked = member.getStatus() == MemberStatus.ACTIVE
                && remainingUnpaid == 0
                && !hasOverdueActive;

        return new FineSettlementResult(
                fine.getFineId(),
                loan.getLoanId(),
                member.getMemberId(),
                scale(fine.getAmount()),
                fine.getCurrency() == null ? FineCalculator.CURRENCY : fine.getCurrency(),
                targetStatus,
                today,
                librarian.getUsername(),
                remainingUnpaid,
                unblocked
        );
    }

    private static BigDecimal scale(BigDecimal amount) {
        return (amount == null ? BigDecimal.ZERO : amount).setScale(2, RoundingMode.HALF_UP);
    }
}
