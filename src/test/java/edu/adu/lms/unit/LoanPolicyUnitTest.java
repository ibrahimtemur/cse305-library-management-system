/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure JUnit 5 unit tests for LoanPolicy quota and duration constants (BR-002, BR-003, BR-006).
 */
package edu.adu.lms.unit;

import edu.adu.lms.circulation.LoanPolicy;
import edu.adu.lms.domain.enums.MemberType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanPolicyUnitTest {

    @ParameterizedTest
    @CsvSource({
            "STUDENT, 3",
            "ADMINISTRATIVE_STAFF, 3",
            "ACADEMIC_STAFF, 7"
    })
    @DisplayName("maxLoansFor enforces BR-002 quotas by MemberType")
    void maxLoansByMemberType(MemberType type, int expectedQuota) {
        assertThat(LoanPolicy.maxLoansFor(type)).isEqualTo(expectedQuota);
    }

    @Test
    @DisplayName("maxLoansFor rejects null MemberType")
    void maxLoansRejectsNull() {
        assertThatThrownBy(() -> LoanPolicy.maxLoansFor(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Standard loan and post-renewal cooldown durations are 30 days")
    void standardDurationsAreThirtyDays() {
        assertThat(LoanPolicy.STANDARD_LOAN_DAYS).isEqualTo(30);
        assertThat(LoanPolicy.COOLDOWN_DAYS).isEqualTo(30);
    }
}
