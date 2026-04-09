package com.parking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * GarageSession
 *
 * Manages a parking garage session that can process multiple vehicles.
 * Delegates fee calculation to ParkingFeeCalculator and accumulates
 * individual vehicle fees into a grand total.
 */
public class GarageSession {

    /** Result record for a single processed vehicle. */
    public static class VehicleResult {
        private final String vehicleId;
        private final double fee;

        /**
         * @param vehicleId  A label identifying the vehicle (e.g. "Vehicle 1").
         * @param fee        The calculated fee for this vehicle.
         */
        public VehicleResult(String vehicleId, double fee) {
            this.vehicleId = vehicleId;
            this.fee       = fee;
        }

        /** @return The vehicle identifier. */
        public String getVehicleId() { return vehicleId; }

        /** @return The fee charged for this vehicle. */
        public double getFee()       { return fee; }

        @Override
        public String toString() {
            return String.format("%s: $%.2f", vehicleId, fee);
        }
    }

    // --- State ---
    private final ParkingFeeCalculator calculator;
    private final List<VehicleResult>  results;
    private double                     grandTotal;

    /** Constructs a new, empty garage session. */
    public GarageSession() {
        this.calculator = new ParkingFeeCalculator();
        this.results    = new ArrayList<>();
        this.grandTotal = 0.0;
    }

    /**
     * Processes a vehicle and records its fee.
     *
     * @param vehicleId     A label for this vehicle.
     * @param hours         Hours parked (>= 0).
     * @param minutes       Additional minutes parked (0-59).
     * @param isWeekend     True if parking on a weekend.
     * @param isPremium     True if the driver holds a premium membership.
     * @param isLostTicket  True if the ticket was lost.
     * @return              The fee charged for this vehicle.
     */
    public double processVehicle(String vehicleId,
                                  int hours, int minutes,
                                  boolean isWeekend,
                                  boolean isPremium,
                                  boolean isLostTicket) {

        double fee = calculator.calculateFee(hours, minutes,
                                             isWeekend, isPremium, isLostTicket);
        results.add(new VehicleResult(vehicleId, fee));
        grandTotal += fee;
        return fee;
    }

    /**
     * Returns an unmodifiable view of all vehicle results recorded so far.
     *
     * @return List of VehicleResult entries in the order they were processed.
     */
    public List<VehicleResult> getResults() {
        return Collections.unmodifiableList(results);
    }

    /**
     * Returns the accumulated total fee for all vehicles processed.
     *
     * @return Grand total in dollars.
     */
    public double getGrandTotal() {
        return grandTotal;
    }

    /** Resets the session, clearing all vehicle results and the grand total. */
    public void reset() {
        results.clear();
        grandTotal = 0.0;
    }
}
