/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Availability filter options for catalog search (LMS-004).
 */
package edu.adu.lms.catalog;

import java.util.Locale;

public enum AvailabilityFilter {
    ALL,
    AVAILABLE_ONLY,
    REFERENCE_ONLY;

    public static AvailabilityFilter fromParam(String raw) {
        if (raw == null || raw.isBlank()) {
            return ALL;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        for (AvailabilityFilter filter : values()) {
            if (filter.name().equals(normalized)) {
                return filter;
            }
        }
        return ALL;
    }
}
