/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Read-only catalog search result projection DTO (LMS-004).
 */
package edu.adu.lms.catalog;

import java.util.List;

public record BookSummary(
        String isbn13,
        String title,
        String subtitle,
        List<String> authors,
        String publisher,
        Integer firstPublishYear,
        String category,
        boolean referenceOnly,
        long totalCopies,
        long availableCopies
) {
}
