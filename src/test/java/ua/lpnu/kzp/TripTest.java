package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TripTest {

    @Test
    void constructorCreatesValidTripAndFormatsToStringWithRootLocale() {
        Trip trip = new Trip("MAN TGX", "Іваненко І.І.", 600.0, 150.0, "2026-03-02");

        assertEquals("MAN TGX", trip.getVehicle());
        assertEquals("Іваненко І.І.", trip.getDriver());
        assertEquals(600.0, trip.getKm(), 0.0001);
        assertEquals(150.0, trip.getFuelLiters(), 0.0001);
        assertEquals("2026-03-02", trip.getDate());
        assertTrue(trip.toString().contains("600.00 км, 150.00 л"));
    }

    @Test
    void constructorAllowsZeroFuelBoundaryCase() {
        Trip electricTrip = new Trip("Tesla Semi", "Коваль О.П.", 120.5, 0.0, "2026-03-05");
        assertEquals(0.0, electricTrip.getFuelLiters(), 0.0001);
    }

    @Test
    void constructorRejectsNullAndBlankStrings() {
        assertThrows(NullPointerException.class,
                () -> new Trip(null, "Петренко", 100.0, 10.0, "2026-03-01"));
        assertThrows(NullPointerException.class,
                () -> new Trip("Volvo", null, 100.0, 10.0, "2026-03-01"));
        assertThrows(NullPointerException.class,
                () -> new Trip("Volvo", "Петренко", 100.0, 10.0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Trip("   ", "Петренко", 100.0, 10.0, "2026-03-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new Trip("Volvo", "", 100.0, 10.0, "2026-03-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new Trip("Volvo", "Петренко", 100.0, 10.0, "  "));
    }

    @Test
    void constructorRejectsInvalidNumbersAndNonFiniteValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new Trip("Volvo", "Петренко", 0.0, 10.0, "2026-03-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new Trip("Volvo", "Петренко", -50.0, 10.0, "2026-03-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new Trip("Volvo", "Петренко", 100.0, -1.0, "2026-03-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new Trip("Volvo", "Петренко", Double.NaN, 10.0, "2026-03-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new Trip("Volvo", "Петренко", Double.POSITIVE_INFINITY, 10.0, "2026-03-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new Trip("Volvo", "Петренко", 100.0, Double.NEGATIVE_INFINITY, "2026-03-01"));
    }

    @Test
    void fromCsvParsesValidAndRejectsMalformedLines() {
        Trip trip = Trip.fromCsv("Mercedes Sprinter;Петренко П.П.;200.0;20.0;2026-03-01");
        assertEquals("Mercedes Sprinter", trip.getVehicle());
        assertEquals(200.0, trip.getKm(), 0.0001);

        assertThrows(IllegalArgumentException.class, () -> Trip.fromCsv("   "));
        assertThrows(IllegalArgumentException.class, () -> Trip.fromCsv("DAF;Сидоренко;100"));
        assertThrows(IllegalArgumentException.class, () -> Trip.fromCsv("DAF;Сидоренко;abc;25.0;2026-03-04"));
        assertThrows(IllegalArgumentException.class, () -> Trip.fromCsv("DAF;Сидоренко;-10;25.0;2026-03-04"));
    }

    @Test
    void recordsEnforceValueEqualityAndInvariants() {
        MileageFuel mf1 = new MileageFuel(200.0, 20.0);
        MileageFuel mf2 = new MileageFuel(200.0, 20.0);
        assertEquals(mf1, mf2);
        assertThrows(IllegalArgumentException.class, () -> new MileageFuel(0.0, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new MileageFuel(100.0, -5.0));

        TripSummary s1 = new TripSummary(3, 1000.0, 20.4, 600.0);
        TripSummary s2 = new TripSummary(3, 1000.0, 20.4, 600.0);
        assertEquals(s1, s2);
        assertThrows(IllegalArgumentException.class, () -> new TripSummary(-1, 0.0, 0.0, 0.0));
    }
}