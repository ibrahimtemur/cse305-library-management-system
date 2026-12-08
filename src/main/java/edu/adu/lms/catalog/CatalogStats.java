/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Aggregate catalog header counters DTO (LMS-004).
 */
package edu.adu.lms.catalog;

public record CatalogStats(
        long totalBooks,
        long totalCopies,
        long categoryCount,
        long referenceOnlyCount
) {
}
