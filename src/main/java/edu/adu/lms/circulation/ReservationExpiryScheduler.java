/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring scheduling configuration running periodic READY hold expiry checks when enabled (LMS-012).
 */
package edu.adu.lms.circulation;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "lms.reservation.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class ReservationExpiryScheduler {

    private final ReservationExpiryService reservationExpiryService;

    public ReservationExpiryScheduler(ReservationExpiryService reservationExpiryService) {
        this.reservationExpiryService = reservationExpiryService;
    }

    @Scheduled(fixedDelayString = "${lms.reservation.expiry-check-ms:300000}")
    public void scheduledExpireCheck() {
        reservationExpiryService.expireOverdueHolds();
    }
}
