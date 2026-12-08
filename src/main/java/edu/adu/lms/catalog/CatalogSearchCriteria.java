/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Normalized search, filter, and pagination criteria for catalog queries (LMS-004).
 */
package edu.adu.lms.catalog;

import java.util.Set;

public record CatalogSearchCriteria(
        String query,
        String category,
        AvailabilityFilter availability,
        int page,
        int size
) {
    public static final int DEFAULT_PAGE_SIZE = 10;
    private static final Set<Integer> ALLOWED_PAGE_SIZES = Set.of(10, 25, 50);

    public static CatalogSearchCriteria of(
            String q,
            String category,
            String availability,
            Integer page,
            Integer size
    ) {
        String normalizedQuery = normalizeBlank(q);
        String normalizedCategory = normalizeBlank(category);
        AvailabilityFilter filter = AvailabilityFilter.fromParam(availability);
        int normalizedPage = page == null || page < 0 ? 0 : page;
        int normalizedSize = size != null && ALLOWED_PAGE_SIZES.contains(size) ? size : DEFAULT_PAGE_SIZE;
        return new CatalogSearchCriteria(normalizedQuery, normalizedCategory, filter, normalizedPage, normalizedSize);
    }

    public boolean hasActiveFilters() {
        return query != null || category != null || availability != AvailabilityFilter.ALL;
    }

    private static String normalizeBlank(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
