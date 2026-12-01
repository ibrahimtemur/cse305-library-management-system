/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Seed JSON DTO mapping a record in data/seed/librarians.json (zero credentials).
 */
package edu.adu.lms.seed.dto;

/**
 * Immutable JSON projection for {@code librarians.json}.
 */
public record LibrarianSeedDto(
        String username,
        String displayName,
        String email,
        String role
) {
}
