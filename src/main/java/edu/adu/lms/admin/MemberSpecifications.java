/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: JPA Specifications for case-insensitive member directory search and type/status filters (LMS-006).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MemberSpecifications {

    private static final char LIKE_ESCAPE_CHAR = '\\';

    private MemberSpecifications() {
    }

    public static Specification<Member> fromFilters(String query, MemberType type, MemberStatus status) {
        List<Specification<Member>> specs = new ArrayList<>();
        if (query != null && !query.isBlank()) {
            specs.add(matchesText(query));
        }
        if (type != null) {
            specs.add(hasType(type));
        }
        if (status != null) {
            specs.add(hasStatus(status));
        }
        if (specs.isEmpty()) {
            return (root, cq, cb) -> cb.conjunction();
        }
        return Specification.allOf(specs);
    }

    public static Specification<Member> matchesText(String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return (root, cq, cb) -> cb.conjunction();
        }
        String pattern = "%" + escapeLike(rawQuery.trim().toLowerCase(Locale.ROOT)) + "%";
        return (root, cq, cb) -> {
            Expression<String> fullName = cb.concat(
                    cb.concat(cb.lower(root.get("firstName")), cb.literal(" ")),
                    cb.lower(root.get("lastName"))
            );
            return cb.or(
                    cb.like(cb.lower(root.get("memberId")), pattern, LIKE_ESCAPE_CHAR),
                    cb.like(cb.lower(root.get("firstName")), pattern, LIKE_ESCAPE_CHAR),
                    cb.like(cb.lower(root.get("lastName")), pattern, LIKE_ESCAPE_CHAR),
                    cb.like(fullName, pattern, LIKE_ESCAPE_CHAR),
                    cb.like(cb.lower(root.get("email")), pattern, LIKE_ESCAPE_CHAR),
                    cb.like(cb.lower(root.get("department")), pattern, LIKE_ESCAPE_CHAR)
            );
        };
    }

    public static Specification<Member> hasType(MemberType type) {
        if (type == null) {
            return (root, cq, cb) -> cb.conjunction();
        }
        return (root, cq, cb) -> cb.equal(root.get("memberType"), type);
    }

    public static Specification<Member> hasStatus(MemberStatus status) {
        if (status == null) {
            return (root, cq, cb) -> cb.conjunction();
        }
        return (root, cq, cb) -> cb.equal(root.get("status"), status);
    }

    private static String escapeLike(String value) {
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == LIKE_ESCAPE_CHAR || ch == '%' || ch == '_') {
                sb.append(LIKE_ESCAPE_CHAR);
            }
            sb.append(ch);
        }
        return sb.toString();
    }
}
