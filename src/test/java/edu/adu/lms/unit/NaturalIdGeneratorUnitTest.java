/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for NaturalIdGenerator thread-safe sequence generation and reset behavior (ACT-S3-03).
 */
package edu.adu.lms.unit;

import edu.adu.lms.circulation.NaturalIdGenerator;
import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.NotificationRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NaturalIdGeneratorUnitTest {

    @Mock
    private LoanRepository loanRepository;
    @Mock
    private FineRepository fineRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NaturalIdGenerator generator;

    @Test
    @DisplayName("nextLoanId advances past highest DB suffix and avoids JVM collision on repeat calls")
    void nextLoanIdAdvancesAndIsMonotonic() {
        when(loanRepository.findAllLoanIds()).thenReturn(List.of("LOAN-0001", "LOAN-0164", "BAD-ID"));
        assertThat(generator.nextLoanId()).isEqualTo("LOAN-0165");
        assertThat(generator.nextLoanId()).isEqualTo("LOAN-0166");
    }

    @Test
    @DisplayName("nextLoanId stays strictly monotonic when a concurrent uncommitted tx sees fewer rows (REV-S3-005)")
    void nextLoanIdStaysMonotonicWhenConcurrentTxSeesFewerRows() {
        when(loanRepository.findAllLoanIds())
                .thenReturn(List.of("LOAN-0010", "LOAN-0011"))
                .thenReturn(List.of());
        assertThat(generator.nextLoanId()).isEqualTo("LOAN-0012");
        assertThat(generator.nextLoanId()).isEqualTo("LOAN-0013");
    }

    @Test
    @DisplayName("nextFineId starts at FINE-0001 on empty table and increments monotonically")
    void nextFineIdFormatsFourDigits() {
        when(fineRepository.findAllFineIds()).thenReturn(List.of());
        assertThat(generator.nextFineId()).isEqualTo("FINE-0001");
        assertThat(generator.nextFineId()).isEqualTo("FINE-0002");
    }

    @Test
    @DisplayName("nextReservationId advances past existing RES IDs")
    void nextReservationIdAdvances() {
        when(reservationRepository.findAllReservationIds()).thenReturn(List.of("RES-0005", "RES-0022"));
        assertThat(generator.nextReservationId()).isEqualTo("RES-0023");
    }

    @Test
    @DisplayName("nextNotificationId advances past existing NOTIF IDs")
    void nextNotificationIdAdvances() {
        when(notificationRepository.findAllNotificationIds()).thenReturn(List.of("NOTIF-0009"));
        assertThat(generator.nextNotificationId()).isEqualTo("NOTIF-0010");
    }

    @Test
    @DisplayName("nextFineId ignores malformed IDs while finding numeric max")
    void nextFineIdIgnoresMalformed() {
        when(fineRepository.findAllFineIds()).thenReturn(List.of("INVALID", "FINE-XYZ", "FINE-0047"));
        assertThat(generator.nextFineId()).isEqualTo("FINE-0048");
    }
}
