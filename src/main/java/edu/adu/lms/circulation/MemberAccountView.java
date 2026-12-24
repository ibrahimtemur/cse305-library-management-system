/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Immutable read-model DTO for member self-service portal and librarian member inspection (LMS-013).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.domain.enums.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MemberAccountView(
        Long id,
        String memberId,
        String fullName,
        String email,
        MemberType memberType,
        String department,
        LocalDate registeredOn,
        MemberStatus status,
        boolean suspended,
        int quotaLimit,
        int activeLoanCount,
        int overdueLoanCount,
        BigDecimal unpaidFineTotal,
        int unpaidFineCount,
        int activeCooldownCount,
        int activeReservationCount,
        boolean eligibleToBorrow,
        List<String> circulationBlocks,
        List<ActiveLoanRow> activeLoans,
        List<LoanHistoryRow> loanHistory,
        List<CooldownRow> activeCooldowns,
        List<FineRow> fines,
        List<ReservationRow> reservations
) {

    public record ActiveLoanRow(
            String loanId,
            String isbn13,
            String bookTitle,
            String copyBarcode,
            LocalDate checkoutDate,
            LocalDate dueDate,
            boolean overdue,
            int overdueDays,
            BigDecimal accruedFineAmount,
            String currency,
            int renewalCount
    ) {
    }

    public record LoanHistoryRow(
            String loanId,
            String isbn13,
            String bookTitle,
            String copyBarcode,
            LocalDate checkoutDate,
            LocalDate dueDate,
            LocalDate closedDate,
            LoanStatus status,
            int renewalCount
    ) {
    }

    public record CooldownRow(
            String isbn13,
            String bookTitle,
            String copyBarcode,
            LocalDate returnedOn,
            LocalDate firstAllowedBorrowDate,
            int daysRemaining
    ) {
    }

    public record FineRow(
            String fineId,
            String loanId,
            String bookTitle,
            String copyBarcode,
            int overdueDays,
            BigDecimal amount,
            String currency,
            FineStatus status,
            LocalDate assessedOn,
            LocalDate settledOn,
            String settledByUsername
    ) {
    }

    public record ReservationRow(
            String reservationId,
            String isbn13,
            String bookTitle,
            ReservationStatus status,
            Integer queuePosition,
            LocalDate createdOn,
            String readyCopyBarcode,
            LocalDate readyOn,
            LocalDate holdUntil
    ) {
    }
}
