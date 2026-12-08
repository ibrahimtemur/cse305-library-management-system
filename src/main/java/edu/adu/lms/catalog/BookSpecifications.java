/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: JPA Specifications stub for catalog search and filters (LMS-004).
 */
package edu.adu.lms.catalog;

import edu.adu.lms.domain.Book;
import org.springframework.data.jpa.domain.Specification;

public final class BookSpecifications {

    private BookSpecifications() {
    }

    public static Specification<Book> fromCriteria(CatalogSearchCriteria criteria) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public static Specification<Book> matchesText(String rawQuery) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public static Specification<Book> inCategory(String category) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public static Specification<Book> withAvailability(AvailabilityFilter filter) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
