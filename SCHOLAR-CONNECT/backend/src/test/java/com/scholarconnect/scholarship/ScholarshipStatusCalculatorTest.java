package com.scholarconnect.scholarship;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScholarshipStatusCalculatorTest {

    private final ScholarshipStatusCalculator calculator = new ScholarshipStatusCalculator();

    @Test
    void marksUnverifiedDatesAsVerificationRequired() {
        LocalDate today = LocalDate.of(2026, 9, 1);
        assertEquals(LiveStatus.VERIFICATION_REQUIRED,
                calculator.calculateStatus(null, LocalDate.of(2026, 9, 30), false, true, today));
        assertEquals(LiveStatus.VERIFICATION_REQUIRED,
                calculator.calculateStatus(null, null, true, true, today));
    }

    @Test
    void calculatesOpenClosingSoonUpcomingAndExpiredFromVerifiedDates() {
        LocalDate today = LocalDate.of(2026, 9, 1);
        assertEquals(LiveStatus.UPCOMING,
                calculator.calculateStatus(LocalDate.of(2026, 9, 10), LocalDate.of(2026, 10, 10), true, true, today));
        assertEquals(LiveStatus.CURRENTLY_OPEN,
                calculator.calculateStatus(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 9, 30), true, true, today));
        assertEquals(LiveStatus.CLOSING_SOON,
                calculator.calculateStatus(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 9, 10), true, true, today));
        assertEquals(LiveStatus.EXPIRED,
                calculator.calculateStatus(LocalDate.of(2026, 7, 1), LocalDate.of(2026, 8, 31), true, true, today));
        assertEquals(LiveStatus.CLOSED,
                calculator.calculateStatus(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 9, 30), true, false, today));
    }
}
