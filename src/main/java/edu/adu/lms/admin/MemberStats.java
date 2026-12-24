/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Read-only summary statistics record for the librarian member directory (LMS-006).
 */
package edu.adu.lms.admin;

public record MemberStats(long total, long active, long suspended) {
}
