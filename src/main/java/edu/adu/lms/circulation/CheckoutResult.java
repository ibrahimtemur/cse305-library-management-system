/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Immutable checkout receipt returned upon successful loan creation (LMS-007).
 */
package edu.adu.lms.circulation;

import java.time.LocalDate;

public record CheckoutResult(
        String loanId,
        String memberId,
        String memberFullName,
        String copyBarcode,
        String bookTitle,
        LocalDate checkoutDate,
        LocalDate dueDate
) {
}
