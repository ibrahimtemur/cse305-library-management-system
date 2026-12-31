/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Immutable receipt DTO returned after a successful transactional desk return including hold promotion outcome (LMS-010, LMS-017).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReturnResult(
        String loanId,
        String copyBarcode,
        String bookIsbn13,
        String bookTitle,
        String memberId,
        String memberFullName,
        LocalDate checkoutDate,
        LocalDate dueDate,
        LocalDate returnDate,
        int overdueDays,
        boolean fineAssessed,
        String fineId,
        BigDecimal fineAmount,
        FineStatus fineStatus,
        String currency,
        long waitingReservationCount,
        BookCopyStatus resultingCopyStatus,
        String promotedReservationId,
        String promotedMemberId,
        LocalDate promotedHoldUntil,
        LocalDate firstAllowedBorrowDate
) {
    public ReturnResult(
            String loanId,
            String copyBarcode,
            String bookIsbn13,
            String bookTitle,
            String memberId,
            String memberFullName,
            LocalDate checkoutDate,
            LocalDate dueDate,
            LocalDate returnDate,
            int overdueDays,
            boolean fineAssessed,
            String fineId,
            BigDecimal fineAmount,
            FineStatus fineStatus,
            String currency,
            long waitingReservationCount,
            BookCopyStatus resultingCopyStatus,
            String promotedReservationId,
            String promotedMemberId,
            LocalDate promotedHoldUntil
    ) {
        this(loanId, copyBarcode, bookIsbn13, bookTitle, memberId, memberFullName,
                checkoutDate, dueDate, returnDate, overdueDays, fineAssessed, fineId,
                fineAmount, fineStatus, currency, waitingReservationCount, resultingCopyStatus,
                promotedReservationId, promotedMemberId, promotedHoldUntil, null);
    }

    public boolean promotedToHold() {
        return promotedReservationId != null;
    }
}
