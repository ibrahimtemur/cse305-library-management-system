/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Read-only book detail projection DTO including copy inventory and status breakdown (LMS-004).
 */
package edu.adu.lms.catalog;

import edu.adu.lms.domain.enums.BookCopyStatus;

import java.util.List;
import java.util.Map;

public record BookDetail(
        String isbn13,
        String title,
        String subtitle,
        List<String> authors,
        String publisher,
        Integer firstPublishYear,
        String category,
        List<String> subjects,
        Integer pageCount,
        Long coverId,
        String coverUrl,
        String openLibraryWorkKey,
        boolean referenceOnly,
        List<CopyItem> copies,
        long totalCopies,
        long availableCopies,
        Map<BookCopyStatus, Long> statusCounts
) {
    public long countForStatus(BookCopyStatus status) {
        return statusCounts == null || status == null ? 0L : statusCounts.getOrDefault(status, 0L);
    }

    public record CopyItem(String barcode, BookCopyStatus status) {
    }
}
