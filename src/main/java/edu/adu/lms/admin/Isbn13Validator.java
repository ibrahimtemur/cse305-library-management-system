/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Utility for normalizing and checksum-validating ISBN-13 identifiers (LMS-005).
 */
package edu.adu.lms.admin;

public final class Isbn13Validator {

    private Isbn13Validator() {
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replaceAll("[\\s-]+", "").trim();
    }

    public static boolean isValid(String raw) {
        String normalized = normalize(raw);
        if (!normalized.matches("\\d{13}")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = normalized.charAt(i) - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        int expectedCheck = (10 - (sum % 10)) % 10;
        int actualCheck = normalized.charAt(12) - '0';
        return expectedCheck == actualCheck;
    }

    public static String validateAndNormalize(String raw) {
        String normalized = normalize(raw);
        if (!isValid(normalized)) {
            throw new InvalidIsbnException("Invalid ISBN-13: must be 13 digits with a valid check digit.");
        }
        return normalized;
    }
}
