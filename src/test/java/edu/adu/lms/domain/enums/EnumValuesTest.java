/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies all 6 HW01 domain enumerations (21 constants in v1.0 per DEC-31) and NotificationType (3 constants).
 */
package edu.adu.lms.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EnumValuesTest {

    @Test
    @DisplayName("All 6 core domain enums contain the 21 v1.0 values (DEC-31 extended ReservationStatus) and NotificationType has 3 values")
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
                ReservationStatus.READY,
                ReservationStatus.FULFILLED,
                ReservationStatus.CANCELLED,
                ReservationStatus.EXPIRED
        );
        assertThat(NotificationType.values()).containsExactly(
                NotificationType.HOLD_READY,
                NotificationType.HOLD_EXPIRED,
                NotificationType.RESERVATION_CANCELLED
        );

        int totalConstants = MemberType.values().length
                + MemberStatus.values().length
                + BookCopyStatus.values().length
                + LoanStatus.values().length
                + FineStatus.values().length
                + ReservationStatus.values().length;
        assertThat(totalConstants).isEqualTo(21);
    }

    @Test
    @DisplayName("ReservationStatus.isOpen returns true only for WAITING and READY")
    void reservationStatusOpenHelper() {
        assertThat(ReservationStatus.WAITING.isOpen()).isTrue();
        assertThat(ReservationStatus.READY.isOpen()).isTrue();
        assertThat(ReservationStatus.FULFILLED.isOpen()).isFalse();
        assertThat(ReservationStatus.CANCELLED.isOpen()).isFalse();
        assertThat(ReservationStatus.EXPIRED.isOpen()).isFalse();
    }
}
