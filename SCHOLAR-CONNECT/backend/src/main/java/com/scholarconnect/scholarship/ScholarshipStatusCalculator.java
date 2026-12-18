package com.scholarconnect.scholarship;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class ScholarshipStatusCalculator {

    private static final long CLOSING_SOON_DAYS = 14;

    /**
     * Determines scholarship live status strictly from verified application dates and current date.
     * Unverified or missing deadline information defaults to VERIFICATION_REQUIRED.
     */
    public LiveStatus calculateStatus(LocalDate startDate, LocalDate deadline, boolean datesVerified, boolean active, LocalDate today) {
        if (!active) {
            return LiveStatus.CLOSED;
        }
        if (!datesVerified || deadline == null) {
            if (deadline != null && deadline.isBefore(today)) {
                return LiveStatus.EXPIRED;
            }
            return LiveStatus.VERIFICATION_REQUIRED;
        }
        if (startDate != null && startDate.isAfter(today)) {
            return LiveStatus.UPCOMING;
        }
        if (deadline.isBefore(today)) {
            return LiveStatus.EXPIRED;
        }
        long daysLeft = ChronoUnit.DAYS.between(today, deadline);
        if (daysLeft <= CLOSING_SOON_DAYS) {
            return LiveStatus.CLOSING_SOON;
        }
        return LiveStatus.CURRENTLY_OPEN;
    }
}
