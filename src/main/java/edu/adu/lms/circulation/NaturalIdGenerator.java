/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Thread-safe natural business key generator avoiding JVM MAX(id)+1 collisions across concurrent transactions while safely resetting after test wipes (ACT-S3-03 / REV-S2-004).
 */
package edu.adu.lms.circulation;

import edu.adu.lms.repository.FineRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.NotificationRepository;
import edu.adu.lms.repository.ReservationRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class NaturalIdGenerator {

    private static final Pattern LOAN_PATTERN = Pattern.compile("^LOAN-(\\d+)$");
    private static final Pattern FINE_PATTERN = Pattern.compile("^FINE-(\\d+)$");
    private static final Pattern RES_PATTERN = Pattern.compile("^RES-(\\d+)$");
    private static final Pattern NOTIF_PATTERN = Pattern.compile("^NOTIF-(\\d+)$");

    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final NotificationRepository notificationRepository;

    private long lastLoanNumber = 0;
    private int lastObservedLoanCount = 0;

    private long lastFineNumber = 0;
    private int lastObservedFineCount = 0;

    private long lastReservationNumber = 0;
    private int lastObservedResCount = 0;

    private long lastNotificationNumber = 0;
    private int lastObservedNotifCount = 0;

    public NaturalIdGenerator(
            LoanRepository loanRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository,
            NotificationRepository notificationRepository
    ) {
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.notificationRepository = notificationRepository;
    }

    public synchronized String nextLoanId() {
        List<String> existing = loanRepository.findAllLoanIds();
        long dbMax = findMaxSuffix(existing, LOAN_PATTERN);
        if (existing.size() < lastObservedLoanCount) {
            lastLoanNumber = dbMax;
        } else {
            lastLoanNumber = Math.max(lastLoanNumber, dbMax);
        }
        lastLoanNumber++;
        lastObservedLoanCount = existing.size();
        return String.format("LOAN-%04d", lastLoanNumber);
    }

    public synchronized String nextFineId() {
        List<String> existing = fineRepository.findAllFineIds();
        long dbMax = findMaxSuffix(existing, FINE_PATTERN);
        if (existing.size() < lastObservedFineCount) {
            lastFineNumber = dbMax;
        } else {
            lastFineNumber = Math.max(lastFineNumber, dbMax);
        }
        lastFineNumber++;
        lastObservedFineCount = existing.size();
        return String.format("FINE-%04d", lastFineNumber);
    }

    public synchronized String nextReservationId() {
        List<String> existing = reservationRepository.findAllReservationIds();
        long dbMax = findMaxSuffix(existing, RES_PATTERN);
        if (existing.size() < lastObservedResCount) {
            lastReservationNumber = dbMax;
        } else {
            lastReservationNumber = Math.max(lastReservationNumber, dbMax);
        }
        lastReservationNumber++;
        lastObservedResCount = existing.size();
        return String.format("RES-%04d", lastReservationNumber);
    }

    public synchronized String nextNotificationId() {
        List<String> existing = notificationRepository.findAllNotificationIds();
        long dbMax = findMaxSuffix(existing, NOTIF_PATTERN);
        if (existing.size() < lastObservedNotifCount) {
            lastNotificationNumber = dbMax;
        } else {
            lastNotificationNumber = Math.max(lastNotificationNumber, dbMax);
        }
        lastNotificationNumber++;
        lastObservedNotifCount = existing.size();
        return String.format("NOTIF-%04d", lastNotificationNumber);
    }

    static long findMaxSuffix(List<String> existingIds, Pattern pattern) {
        long max = 0;
        if (existingIds == null) {
            return 0;
        }
        for (String existingId : existingIds) {
            if (existingId == null) {
                continue;
            }
            Matcher matcher = pattern.matcher(existingId.trim());
            if (matcher.matches()) {
                long value = Long.parseLong(matcher.group(1));
                if (value > max) {
                    max = value;
                }
            }
        }
        return max;
    }
}
