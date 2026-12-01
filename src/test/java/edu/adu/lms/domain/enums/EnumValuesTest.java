/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies all 6 HW01 domain enumerations and their exact 18 enum constants.
 */
package edu.adu.lms.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EnumValuesTest {

    @Test
    @DisplayName("All 6 domain enums contain the exact 18 HW01 v1.2 values")
    void allEnumsContainExpectedValues() {
        assertThat(MemberType.values()).containsExactly(
                MemberType.STUDENT,
                MemberType.ACADEMIC_STAFF,
                MemberType.ADMINISTRATIVE_STAFF
        );
        assertThat(MemberStatus.values()).containsExactly(
                MemberStatus.ACTIVE,
                MemberStatus.SUSPENDED
        );
        assertThat(BookCopyStatus.values()).containsExactly(
                BookCopyStatus.AVAILABLE,
                BookCopyStatus.LOANED,
                BookCopyStatus.RESERVED,
                BookCopyStatus.MAINTENANCE,
                BookCopyStatus.LOST
        );
        assertThat(LoanStatus.values()).containsExactly(
                LoanStatus.ACTIVE,
                LoanStatus.RETURNED,
                LoanStatus.LOST
        );
        assertThat(FineStatus.values()).containsExactly(
                FineStatus.UNPAID,
                FineStatus.PAID,
                FineStatus.WAIVED
        );
        assertThat(ReservationStatus.values()).containsExactly(
                ReservationStatus.WAITING,
                ReservationStatus.READY
        );

        int totalConstants = MemberType.values().length
                + MemberStatus.values().length
                + BookCopyStatus.values().length
                + LoanStatus.values().length
                + FineStatus.values().length
                + ReservationStatus.values().length;
        assertThat(totalConstants).isEqualTo(18);
    }
}
