package com.parking;

/**
 * Filename: ParkingFeeCalculatorTest.java
 * Author: Stephen Ajuebor & Abban Kelvin Kwabena
 * Date: Ape 04, 2026
 * Description: JUnit 5 unit tests for ParkingFeeCalculator.
 * 							Each test method targets an individual business rule in isolation so
 * 							that failures are easy to pinpoint.
 */

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ParkingFeeCalculator Unit Tests")
class ParkingFeeCalculatorTest {

    private ParkingFeeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ParkingFeeCalculator();
    }

    // ============================================================
    // Free period (0 – 30 minutes)
    // ============================================================

    @Test
    @DisplayName("Zero duration should be free")
    void zeroDurationIsFree() {
        double fee = calculator.calculateFee(0, 0, false, false, false);
        assertEquals(0.00, fee, 0.001);
    }

    @Test
    @DisplayName("Exactly 30 minutes should be free")
    void thirtyMinutesIsFree() {
        double fee = calculator.calculateFee(0, 30, false, false, false);
        assertEquals(0.00, fee, 0.001);
    }

    @Test
    @DisplayName("15 minutes should be free")
    void fifteenMinutesIsFree() {
        double fee = calculator.calculateFee(0, 15, false, false, false);
        assertEquals(0.00, fee, 0.001);
    }

    // ============================================================
    // Flat rate ($5 from 31 min to 2 hours)
    // ============================================================

    @Test
    @DisplayName("31 minutes should cost the flat rate of $5")
    void thirtyOneMinutesCostsFlatRate() {
        double fee = calculator.calculateFee(0, 31, false, false, false);
        assertEquals(5.00, fee, 0.001);
    }

    @Test
    @DisplayName("Exactly 2 hours should cost the flat rate of $5")
    void twoHoursCostsFlatRate() {
        double fee = calculator.calculateFee(2, 0, false, false, false);
        assertEquals(5.00, fee, 0.001);
    }

    @ParameterizedTest(name = "{0}h {1}m should be $5.00 (flat rate)")
    @CsvSource({"0,31", "1,0", "1,30", "2,0"})
    @DisplayName("All durations within flat-rate window cost $5")
    void flatRateWindow(int hours, int minutes) {
        double fee = calculator.calculateFee(hours, minutes, false, false, false);
        assertEquals(5.00, fee, 0.001);
    }

    // ============================================================
    // Hourly rate ($2/hr after 2 hours, partial hours rounded up)
    // ============================================================

    @Test
    @DisplayName("2 hours 1 minute: $5 flat + 1 extra hour = $7")
    void twoHoursOneMinute() {
        double fee = calculator.calculateFee(2, 1, false, false, false);
        assertEquals(7.00, fee, 0.001);
    }

    @Test
    @DisplayName("3 hours: $5 flat + 1 extra hour = $7")
    void threeHours() {
        double fee = calculator.calculateFee(3, 0, false, false, false);
        assertEquals(7.00, fee, 0.001);
    }

    @Test
    @DisplayName("3 hours 30 minutes: $5 flat + 2 extra hours (partial rounded up) = $9")
    void threeHoursThirty() {
        double fee = calculator.calculateFee(3, 30, false, false, false);
        assertEquals(9.00, fee, 0.001);
    }

    @Test
    @DisplayName("5 hours: $5 flat + 3 extra hours = $11")
    void fiveHours() {
        double fee = calculator.calculateFee(5, 0, false, false, false);
        assertEquals(11.00, fee, 0.001);
    }

    // ============================================================
    // Daily maximum ($20 cap)
    // ============================================================

    @Test
    @DisplayName("Parking that would exceed $20 is capped at $20")
    void dailyMaximumCap() {
        // 12 hours: $5 + (10 * $2) = $25, but capped at $20
        double fee = calculator.calculateFee(12, 0, false, false, false);
        assertEquals(20.00, fee, 0.001);
    }

    @Test
    @DisplayName("24 hours is also capped at $20")
    void fullDayIsCapppedAtMax() {
        double fee = calculator.calculateFee(24, 0, false, false, false);
        assertEquals(20.00, fee, 0.001);
    }

    // ============================================================
    // Lost ticket ($25 flat fee)
    // ============================================================

    @Test
    @DisplayName("Lost ticket charges $25 regardless of duration")
    void lostTicketFee() {
        double fee = calculator.calculateFee(1, 0, false, false, true);
        assertEquals(25.00, fee, 0.001);
    }

    @Test
    @DisplayName("Lost ticket overrides free period")
    void lostTicketOverridesFreePeriod() {
        double fee = calculator.calculateFee(0, 15, false, false, true);
        assertEquals(25.00, fee, 0.001);
    }

    @Test
    @DisplayName("Lost ticket overrides daily maximum")
    void lostTicketOverridesDailyMax() {
        double fee = calculator.calculateFee(24, 0, false, false, true);
        assertEquals(25.00, fee, 0.001);
    }

    // ============================================================
    // Weekend surcharge (+$3)
    // ============================================================

    @Test
    @DisplayName("Weekend adds $3 to the flat-rate fee")
    void weekendSurchargeOnFlatRate() {
        // $5 flat + $3 weekend = $8
        double fee = calculator.calculateFee(1, 0, true, false, false);
        assertEquals(8.00, fee, 0.001);
    }

    @Test
    @DisplayName("Weekend adds $3 to an hourly-rate fee")
    void weekendSurchargeOnHourlyRate() {
        // 3 hrs = $7 + $3 weekend = $10
        double fee = calculator.calculateFee(3, 0, true, false, false);
        assertEquals(10.00, fee, 0.001);
    }

    @Test
    @DisplayName("Weekend surcharge is NOT applied on a weekday")
    void noWeekendSurchargeOnWeekday() {
        double fee = calculator.calculateFee(1, 0, false, false, false);
        assertEquals(5.00, fee, 0.001);
    }

    // ============================================================
    // Premium member discount (10% off)
    // ============================================================

    @Test
    @DisplayName("Premium member receives 10% off the flat rate")
    void premiumDiscountOnFlatRate() {
        // $5 * 0.90 = $4.50
        double fee = calculator.calculateFee(1, 0, false, true, false);
        assertEquals(4.50, fee, 0.001);
    }

    @Test
    @DisplayName("Premium member receives 10% off an hourly-rate fee")
    void premiumDiscountOnHourlyRate() {
        // 3 hrs = $7 * 0.90 = $6.30
        double fee = calculator.calculateFee(3, 0, false, true, false);
        assertEquals(6.30, fee, 0.001);
    }

    @Test
    @DisplayName("Premium discount applies after weekend surcharge")
    void premiumDiscountAfterWeekendSurcharge() {
        // 1 hr flat $5 + $3 weekend = $8; 10% off = $7.20
        double fee = calculator.calculateFee(1, 0, true, true, false);
        assertEquals(7.20, fee, 0.001);
    }

    // ============================================================
    // Input validation
    // ============================================================

    @Test
    @DisplayName("Negative hours throws IllegalArgumentException")
    void negativeHoursThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateFee(-1, 0, false, false, false));
    }

    @Test
    @DisplayName("Negative minutes throws IllegalArgumentException")
    void negativeMinutesThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateFee(0, -30, false, false, false));
    }

    @Test
    @DisplayName("Minutes above 59 throws IllegalArgumentException")
    void minutesAbove59Throws() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateFee(1, 75, false, false, false));
    }

    @Test
    @DisplayName("Zero hours and zero minutes is valid (no exception)")
    void zeroDurationDoesNotThrow() {
        assertDoesNotThrow(
            () -> calculator.calculateFee(0, 0, false, false, false));
    }
}
