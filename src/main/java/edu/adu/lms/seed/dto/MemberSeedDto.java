/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Seed JSON DTO mapping a record in data/seed/members.json.
 */
package edu.adu.lms.seed.dto;

import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;

import java.time.LocalDate;

/**
 * Immutable JSON projection for {@code members.json}.
 */
public record MemberSeedDto(
        String memberId,
        String firstName,
        String lastName,
        String email,
        MemberType memberType,
        MemberStatus status,
        String department,
        LocalDate registeredOn
) {
}
