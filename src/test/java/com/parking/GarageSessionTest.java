package com.parking;

/**
Filename: GarageSessionTest.java
 Author: Stephen Ajuebor & Abban Kelvin Kwabena
  Date: Apr 4, 2026 6:51:19 AM
Description: JUnit Platform Suite that discovers and executes all Cucumber feature files
*            located under src/test/resources/features.
*
*/

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


@DisplayName("GarageSession Unit Tests")
class GarageSessionTest {

    private GarageSession session;

    @BeforeEach
    void setUp() {
        session = new GarageSession();
    }

    // ============================================================
    // Single vehicle
    // ============================================================

    @Test
    @DisplayName("Processing one vehicle records its fee and grand total")
    void singleVehicle() {
        double fee = session.processVehicle("Vehicle 1", 1, 0, false, false, false);

        assertEquals(5.00, fee, 0.001);
        assertEquals(1, session.getResults().size());
        assertEquals(5.00, session.getGrandTotal(), 0.001);
    }

    // ============================================================
    // Multiple vehicles
    // ============================================================

    @Test
    @DisplayName("Processing multiple vehicles accumulates the grand total")
    void multipleVehicles() {
        session.processVehicle("Vehicle 1", 0, 45, false, false, false); // $5.00
        session.processVehicle("Vehicle 2", 3, 0,  false, false, false); // $7.00
        session.processVehicle("Vehicle 3", 0, 20, false, false, false); // $0.00

        List<GarageSession.VehicleResult> results = session.getResults();
        assertEquals(3, results.size());
        assertEquals(5.00,  results.get(0).getFee(), 0.001);
        assertEquals(7.00,  results.get(1).getFee(), 0.001);
        assertEquals(0.00,  results.get(2).getFee(), 0.001);
        assertEquals(12.00, session.getGrandTotal(), 0.001);
    }

    @Test
    @DisplayName("Vehicle IDs are recorded in order")
    void vehicleIdsRecordedInOrder() {
        session.processVehicle("Car A", 1, 0, false, false, false);
        session.processVehicle("Car B", 2, 0, false, false, false);

        List<GarageSession.VehicleResult> results = session.getResults();
        assertEquals("Car A", results.get(0).getVehicleId());
        assertEquals("Car B", results.get(1).getVehicleId());
    }

    // ============================================================
    // Grand total with modifiers
    // ============================================================

    @Test
    @DisplayName("Grand total accounts for premium discounts and lost tickets")
    void grandTotalWithModifiers() {
        // $5 * 0.90 = $4.50  (premium)
        session.processVehicle("Vehicle 1", 1, 0, false, true,  false);
        // $25.00              (lost ticket)
        session.processVehicle("Vehicle 2", 0, 0, false, false, true);
        // $5 + $3 = $8.00    (weekend)
        session.processVehicle("Vehicle 3", 2, 0, true,  false, false);

        assertEquals(37.50, session.getGrandTotal(), 0.001);
    }

    // ============================================================
    // Session reset
    // ============================================================

    @Test
    @DisplayName("Resetting the session clears results and grand total")
    void resetClearsSession() {
        session.processVehicle("Vehicle 1", 1, 0, false, false, false);
        session.reset();

        assertEquals(0,    session.getResults().size());
        assertEquals(0.00, session.getGrandTotal(), 0.001);
    }

    @Test
    @DisplayName("New vehicles after reset are recorded independently")
    void vehiclesAfterReset() {
        session.processVehicle("Vehicle 1", 3, 0, false, false, false); // $7.00
        session.reset();

        session.processVehicle("Vehicle 2", 1, 0, false, false, false); // $5.00
        assertEquals(1,    session.getResults().size());
        assertEquals(5.00, session.getGrandTotal(), 0.001);
    }

    // ============================================================
    // Empty session
    // ============================================================

    @Test
    @DisplayName("A new session has no results and a $0 grand total")
    void emptySessionDefaults() {
        assertEquals(0,    session.getResults().size());
        assertEquals(0.00, session.getGrandTotal(), 0.001);
    }
}
