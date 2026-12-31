/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Result DTO returned after successfully renewing an active loan once for +30 days (LMS-014, BR-005).
 */
package edu.adu.lms.circulation;

import java.time.LocalDate;

public record LoanRenewalResult(
        String loanId,
        String memberId,
        String bookTitle,
        String copyBarcode,
        LocalDate previousDueDate,
        LocalDate newDueDate,
        LocalDate renewedOn,
        int renewalCount
) {
}
