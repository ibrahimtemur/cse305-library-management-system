/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Immutable view DTO for an ACTIVE overdue loan with live uncapped accrual preview (LMS-009).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.domain.enums.FineStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OverdueLoanView(
        String loanId,
        String memberId,
        String memberFullName,
        MemberType memberType,
        MemberStatus memberStatus,
        String bookTitle,
        String bookAuthors,
        String copyBarcode,
        LocalDate dueDate,
        int overdueDays,
        BigDecimal accruedAmount,
        String currency,
        String existingFineId,
        FineStatus existingFineStatus,
        boolean syncNeeded
) {
}
