/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Seed JSON DTO mapping a record in data/seed/books-openlibrary.json.
 */
package edu.adu.lms.seed.dto;

import java.util.List;

/**
 * Immutable JSON projection for {@code books-openlibrary.json}.
 */
public record BookSeedDto(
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
        boolean referenceOnly
) {
}
