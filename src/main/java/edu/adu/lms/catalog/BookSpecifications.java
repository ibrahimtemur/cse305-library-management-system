/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: JPA Specifications for case-insensitive catalog search and category/availability filters (LMS-004).
 */
package edu.adu.lms.catalog;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.enums.BookCopyStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class BookSpecifications {

    private static final char LIKE_ESCAPE_CHAR = '\\';

    private BookSpecifications() {
    }

    public static Specification<Book> fromCriteria(CatalogSearchCriteria criteria) {
        if (criteria == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        List<Specification<Book>> specs = new ArrayList<>();
        if (criteria.query() != null && !criteria.query().isBlank()) {
            specs.add(matchesText(criteria.query()));
        }
        if (criteria.category() != null && !criteria.category().isBlank()) {
            specs.add(inCategory(criteria.category()));
        }
        if (criteria.availability() != null && criteria.availability() != AvailabilityFilter.ALL) {
            specs.add(withAvailability(criteria.availability()));
        }
        if (specs.isEmpty()) {
            return (root, query, cb) -> cb.conjunction();
        }
        return Specification.allOf(specs);
    }

    public static Specification<Book> matchesText(String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String pattern = "%" + escapeLike(rawQuery.trim().toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> {
            Subquery<Long> authorSubquery = query.subquery(Long.class);
            Root<Book> subBook = authorSubquery.from(Book.class);
            Join<Book, String> authorJoin = subBook.join("authors");
            authorSubquery.select(cb.literal(1L)).where(
                    cb.equal(subBook.get("id"), root.get("id")),
                    cb.like(cb.lower(authorJoin), pattern, LIKE_ESCAPE_CHAR)
            );
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern, LIKE_ESCAPE_CHAR),
                    cb.like(cb.lower(root.get("isbn13")), pattern, LIKE_ESCAPE_CHAR),
                    cb.exists(authorSubquery)
            );
        };
    }

    public static Specification<Book> inCategory(String category) {
        if (category == null || category.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String trimmed = category.trim();
        return (root, query, cb) -> cb.equal(root.get("category"), trimmed);
    }

    public static Specification<Book> withAvailability(AvailabilityFilter filter) {
        if (filter == null || filter == AvailabilityFilter.ALL) {
            return (root, query, cb) -> cb.conjunction();
        }
        if (filter == AvailabilityFilter.REFERENCE_ONLY) {
            return (root, query, cb) -> cb.isTrue(root.get("referenceOnly"));
        }
        return (root, query, cb) -> {
            Subquery<Long> copySubquery = query.subquery(Long.class);
            Root<BookCopy> copyRoot = copySubquery.from(BookCopy.class);
            copySubquery.select(cb.literal(1L)).where(
                    cb.equal(copyRoot.get("book"), root),
                    cb.equal(copyRoot.get("status"), BookCopyStatus.AVAILABLE)
            );
            return cb.exists(copySubquery);
        };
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
