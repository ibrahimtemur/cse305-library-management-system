/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Read-model DTO for the librarian fine settlement confirmation page at /desk/fines/{fineId}/settle (LMS-011).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FineDetailView(
        String fineId,
        String loanId,
        LoanStatus loanStatus,
        Long memberDbId,
        String memberId,
        String memberFullName,
        MemberType memberType,
        MemberStatus memberStatus,
        String bookTitle,
        String isbn13,
        String copyBarcode,
        LocalDate checkoutDate,
        LocalDate dueDate,
        LocalDate closedDate,
        int overdueDays,
        BigDecimal amount,
        String currency,
        FineStatus status,
        LocalDate assessedOn,
        LocalDate settledOn,
        String settledByUsername,
        boolean settleable,
        String blockedReason,
        long remainingUnpaidFineCount,
        long activeOverdueLoanCount
) {
}
