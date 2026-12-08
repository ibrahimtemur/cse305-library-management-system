/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Unit tests for ISBN-13 normalization and checksum validation (LMS-005 AC-a).
 */
package edu.adu.lms.admin;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Isbn13ValidatorTest {

    @Test
    @DisplayName("AC-a: Valid raw and hyphenated ISBN-13 values normalize to 13 digits")
    void validIsbn13Normalizes() {
        assertThat(Isbn13Validator.isValid("9780132350884")).isTrue();
        assertThat(Isbn13Validator.validateAndNormalize("978-0-13-235088-4")).isEqualTo("9780132350884");
        assertThat(Isbn13Validator.validateAndNormalize(" 978 999 999 900 7 ")).isEqualTo("9789999999007");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "0132350882",       // 10-digit ISBN
            "978013235088",     // 12 digits
            "97801323508841",   // 14 digits
            "978013235088X",    // non-digit
            "9780132350885",    // bad checksum
            "9789999999008"     // bad checksum
    })
    @DisplayName("AC-a: Invalid, malformed, or bad-checksum ISBN-13 is rejected")
    void invalidIsbn13IsRejected(String candidate) {
        assertThat(Isbn13Validator.isValid(candidate)).isFalse();
        assertThatThrownBy(() -> Isbn13Validator.validateAndNormalize(candidate))
                .isInstanceOf(InvalidIsbnException.class);
    }
}
