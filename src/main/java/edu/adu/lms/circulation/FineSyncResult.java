/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Result summary record returned by idempotent OverdueFineService synchronization (LMS-009).
 */
package edu.adu.lms.circulation;

public record FineSyncResult(
        int created,
        int updated,
        int unchanged,
        int skippedSettled
) {
}
