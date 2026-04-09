package com.parking;

/**
 * ParkingFeeCalculator
 *
 * Calculates the parking fee for a single vehicle based on the
 * duration of stay and applicable modifiers (weekend, premium membership,
 * lost ticket).
 *
 * Business Rules:
 *   - First 30 minutes are free.
 *   - Up to 2 hours (inclusive): flat rate of $5.00.
 *   - After 2 hours: $2.00 per additional hour (partial hours rounded up).
 *   - Maximum daily charge: $20.00.
 *   - Lost ticket: flat fee of $25.00 (overrides all other rules).
 *   - Weekend surcharge: +$3.00 (applied before discount, after cap).
 *   - Premium member discount: 10% off the final fee.
 *   - Negative or invalid time inputs are not allowed.
 */
public class ParkingFeeCalculator {

    // --- Fee constants ---
    private static final double FREE_PERIOD_HOURS     = 0.5;   // first 30 min free
    private static final double FLAT_RATE_FEE         = 5.00;  // up to 2 hours
    private static final double FLAT_RATE_LIMIT_HOURS = 2.0;
    private static final double HOURLY_RATE           = 2.00;  // per hour after 2 hrs
    private static final double DAILY_MAX             = 20.00;
    private static final double LOST_TICKET_FEE       = 25.00;
    private static final double WEEKEND_SURCHARGE     = 3.00;
    private static final double PREMIUM_DISCOUNT_RATE = 0.10;  // 10% off

    /**
     * Calculates the fee for a single parking session.
     *
     * @param hours         Total hours parked (must be >= 0).
     * @param minutes       Additional minutes parked (must be 0-59).
     * @param isWeekend     True if parking occurs on a weekend day.
     * @param isPremium     True if the customer holds a premium membership.
     * @param isLostTicket  True if the ticket has been lost.
     * @return              The calculated fee in dollars.
     * @throws IllegalArgumentException if hours or minutes are invalid.
     */
    public double calculateFee(int hours, int minutes,
                               boolean isWeekend,
                               boolean isPremium,
                               boolean isLostTicket) {

        // --- Input validation ---
        if (hours < 0 || minutes < 0) {
            throw new IllegalArgumentException(
                "Parking duration cannot be negative. Hours: " + hours + ", Minutes: " + minutes);
        }
        if (minutes > 59) {
            throw new IllegalArgumentException(
                "Minutes must be between 0 and 59. Received: " + minutes);
        }

        // Lost ticket overrides all duration-based pricing
        if (isLostTicket) {
            return LOST_TICKET_FEE;
        }

        // Convert total duration to fractional hours
        double totalHours = hours + (minutes / 60.0);

        // --- Duration-based fee ---
        double fee;

        if (totalHours <= FREE_PERIOD_HOURS) {
            // First 30 minutes: free
            fee = 0.00;

        } else if (totalHours <= FLAT_RATE_LIMIT_HOURS) {
            // 31 minutes up to 2 hours: flat $5
            fee = FLAT_RATE_FEE;

        } else {
            // Over 2 hours: $5 flat + $2 per additional hour (partial hours rounded up)
            double extraHours = totalHours - FLAT_RATE_LIMIT_HOURS;
            double extraHoursCeiling = Math.ceil(extraHours);
            fee = FLAT_RATE_FEE + (extraHoursCeiling * HOURLY_RATE);
        }

        // Apply daily maximum before surcharge
        if (fee > DAILY_MAX) {
            fee = DAILY_MAX;
        }

        // --- Weekend surcharge (applied after cap, before discount) ---
        if (isWeekend) {
            fee += WEEKEND_SURCHARGE;
        }

        // --- Premium member discount (applied last) ---
        if (isPremium) {
            fee = fee * (1 - PREMIUM_DISCOUNT_RATE);
            // Round to 2 decimal places to avoid floating-point drift
            fee = Math.round(fee * 100.0) / 100.0;
        }

        return fee;
    }
}
