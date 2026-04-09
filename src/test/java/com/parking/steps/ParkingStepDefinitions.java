package com.parking.steps;

/**
 * Filename: ParkingStepDefinitions.java
 * Author: Stephen Ajuebor & Abban Kelvin Kwabena
 * Date: Ape 04, 2026
 * Description: Cucumber step definitions that wire Gherkin scenario steps to the
 *              ParkingFeeCalculator and GarageSession application classes.Unit 5 unit tests for ParkingFeeCalculator.						
 */

import com.parking.GarageSession;
import com.parking.ParkingFeeCalculator;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;

import java.util.List;
import java.util.Map;

public class ParkingStepDefinitions {

    // --- Shared state across steps within one scenario ---
    private ParkingFeeCalculator calculator;
    private GarageSession        session;

    private double  lastFee;           // fee from the most recent calculateFee call
    private boolean isWeekend   = false;
    private boolean isPremium   = false;
    private boolean isLostTicket = false;
    private Exception caughtException; // captures expected validation errors

    @Before
    public void setUp() {
        calculator     = new ParkingFeeCalculator();
        session        = new GarageSession();
        lastFee        = 0.0;
        isWeekend      = false;
        isPremium      = false;
        isLostTicket   = false;
        caughtException = null;
    }

    // ============================================================
    // Given steps — establish context / preconditions
    // ============================================================

    /**
     * Sets the weekend flag so the next fee calculation applies the surcharge.
     */
    @Given("it is a weekend day")
    public void itIsAWeekendDay() {
        isWeekend = true;
    }

    /**
     * Clears the weekend flag (weekday is the default, but explicit step
     * makes scenarios self-documenting).
     */
    @Given("it is a weekday")
    public void itIsAWeekday() {
        isWeekend = false;
    }

    /**
     * Sets the premium membership flag so the 10% discount is applied.
     */
    @Given("the customer is a premium member")
    public void theCustomerIsAPremiumMember() {
        isPremium = true;
    }

    // ============================================================
    // When steps — perform the action under test
    // ============================================================

    /**
     * Calculates the parking fee for a given duration using current flags.
     *
     * @param hours   Hours component of the parking duration.
     * @param minutes Minutes component of the parking duration.
     */
    @When("a vehicle parks for {int} hours and {int} minutes")
    public void aVehicleParksForHoursAndMinutes(int hours, int minutes) {
        lastFee = calculator.calculateFee(hours, minutes, isWeekend, isPremium, isLostTicket);
    }

    /**
     * Calculates the fee for a lost ticket (no duration considered).
     */
    @When("a vehicle presents a lost ticket")
    public void aVehiclePresentsALostTicket() {
        isLostTicket = true;
        lastFee = calculator.calculateFee(0, 0, isWeekend, isPremium, isLostTicket);
    }

    /**
     * Calculates a lost-ticket fee while also receiving a duration
     * (the duration should be overridden by the lost-ticket rule).
     *
     * @param hours   Hours parked (ignored by lost-ticket rule).
     * @param minutes Minutes parked (ignored by lost-ticket rule).
     */
    @When("a vehicle presents a lost ticket after parking for {int} hours and {int} minutes")
    public void aVehiclePresentsALostTicketAfterParking(int hours, int minutes) {
        isLostTicket = true;
        lastFee = calculator.calculateFee(hours, minutes, isWeekend, isPremium, isLostTicket);
    }

    /**
     * Attempts an invalid fee calculation and captures any exception thrown.
     * Used by validation scenarios that expect an error.
     *
     * @param hours   Potentially invalid hours value.
     * @param minutes Potentially invalid minutes value.
     */
    @When("a vehicle attempts to park for {int} hours and {int} minutes")
    public void aVehicleAttemptsToParksForHoursAndMinutes(int hours, int minutes) {
        try {
            lastFee = calculator.calculateFee(hours, minutes, isWeekend, isPremium, isLostTicket);
        } catch (IllegalArgumentException e) {
            caughtException = e;
        }
    }

    /**
     * Processes multiple vehicles from a DataTable and accumulates totals
     * in the GarageSession.
     *
     * Expected columns: Vehicle, Hours, Minutes, Weekend, Premium, LostTicket
     *
     * @param dataTable Cucumber DataTable with one row per vehicle.
     */
    @When("the following vehicles are processed:")
    public void theFollowingVehiclesAreProcessed(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);

        for (Map<String, String> row : rows) {
            String  vehicleId   = row.get("Vehicle");
            int     hours       = Integer.parseInt(row.get("Hours"));
            int     minutes     = Integer.parseInt(row.get("Minutes"));
            boolean weekend     = Boolean.parseBoolean(row.get("Weekend"));
            boolean premium     = Boolean.parseBoolean(row.get("Premium"));
            boolean lostTicket  = Boolean.parseBoolean(row.get("LostTicket"));

            session.processVehicle(vehicleId, hours, minutes, weekend, premium, lostTicket);
        }
    }

    // ============================================================
    // Then steps — assert expected outcomes
    // ============================================================

    /**
     * Asserts that the most recently calculated fee matches the expected value.
     *
     * @param expectedFee Expected fee in dollars (e.g. 5.00).
     */
    @Then("the parking fee should be ${double}")
    public void theParkingFeeShouldBe(double expectedFee) {
        Assertions.assertEquals(expectedFee, lastFee, 0.001,
            String.format("Expected fee $%.2f but got $%.2f", expectedFee, lastFee));
    }

    /**
     * Asserts each vehicle's fee matches the expected values in the DataTable.
     *
     * Expected columns: Vehicle, Fee
     *
     * @param dataTable Cucumber DataTable with expected fees per vehicle.
     */
    @Then("the individual fees should be:")
    public void theIndividualFeesShouldBe(DataTable dataTable) {
        List<Map<String, String>> expectedRows = dataTable.asMaps(String.class, String.class);
        List<GarageSession.VehicleResult> actualResults = session.getResults();

        Assertions.assertEquals(expectedRows.size(), actualResults.size(),
            "Number of vehicle results does not match expected.");

        for (int i = 0; i < expectedRows.size(); i++) {
            String vehicleId  = expectedRows.get(i).get("Vehicle");
            double expectedFee = Double.parseDouble(expectedRows.get(i).get("Fee"));
            double actualFee   = actualResults.get(i).getFee();

            Assertions.assertEquals(vehicleId, actualResults.get(i).getVehicleId(),
                "Vehicle ID mismatch at row " + i);
            Assertions.assertEquals(expectedFee, actualFee, 0.001,
                String.format("Fee mismatch for %s: expected $%.2f but got $%.2f",
                    vehicleId, expectedFee, actualFee));
        }
    }

    /**
     * Asserts the session's grand total matches the expected value.
     *
     * @param expectedTotal Expected grand total in dollars.
     */
    @Then("the grand total should be ${double}")
    public void theGrandTotalShouldBe(double expectedTotal) {
        Assertions.assertEquals(expectedTotal, session.getGrandTotal(), 0.001,
            String.format("Expected grand total $%.2f but got $%.2f",
                expectedTotal, session.getGrandTotal()));
    }

    /**
     * Asserts that an IllegalArgumentException was raised during the last
     * vehicle attempt — confirming invalid input was properly rejected.
     */
    @Then("the system should raise an invalid input error")
    public void theSystemShouldRaiseAnInvalidInputError() {
        Assertions.assertNotNull(caughtException,
            "Expected an IllegalArgumentException but none was thrown.");
        Assertions.assertInstanceOf(IllegalArgumentException.class, caughtException,
            "Expected IllegalArgumentException but got: " + caughtException.getClass().getName());
    }
}
