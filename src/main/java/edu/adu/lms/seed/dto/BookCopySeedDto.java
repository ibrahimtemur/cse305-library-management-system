/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Seed JSON DTO mapping a record in data/seed/copies.json.
 */
package edu.adu.lms.seed.dto;

import edu.adu.lms.domain.enums.BookCopyStatus;

/**
 * Immutable JSON projection for {@code copies.json}.
 */
public record BookCopySeedDto(
        String barcode,
        String isbn13,
        BookCopyStatus status
) {
}
