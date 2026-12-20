/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: JPA Specifications stub for case-insensitive member directory search and filters (LMS-006 TDD Red).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import org.springframework.data.jpa.domain.Specification;

public final class MemberSpecifications {

    private MemberSpecifications() {
    }

    public static Specification<Member> fromFilters(String query, MemberType type, MemberStatus status) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public static Specification<Member> matchesText(String rawQuery) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public static Specification<Member> hasType(MemberType type) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public static Specification<Member> hasStatus(MemberStatus status) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
