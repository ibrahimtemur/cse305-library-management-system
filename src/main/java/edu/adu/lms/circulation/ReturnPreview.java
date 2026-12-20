/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Immutable read-only preview DTO for the /desk/return confirmation screen (LMS-010).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.MemberType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReturnPreview(
        String normalizedBarcode,
        boolean eligible,
        ReturnRejectionCode rejectionCode,
        String rejectionMessage,
        String loanId,
        String copyBarcode,
        BookCopyStatus currentCopyStatus,
        String bookIsbn13,
        String bookTitle,
        String bookAuthors,
        String memberId,
        String memberFullName,
        MemberType memberType,
        LocalDate checkoutDate,
        LocalDate dueDate,
        LocalDate returnDate,
        int overdueDays,
        BigDecimal accruedFineAmount,
        String currency,
        String existingFineId,
        FineStatus existingFineStatus,
        long waitingReservationCount
) {
}
