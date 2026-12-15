package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import org.junit.jupiter.api.Test;

class TripTest {

    @Test
    void constructorCreatesValidTripAndFormatsToStringWithRootLocale() {
        Trip trip = new PassengerTrip("Renault Master", "Коваленко О. І.", 250.5, 22.5, "2026-09-01");

        assertEquals("Renault Master", trip.getVehicle());
        assertEquals("Коваленко О. І.", trip.getDriver());
        assertEquals(250.5, trip.getKm(), 0.0001);
        assertEquals(22.5, trip.getFuelLiters(), 0.0001);
        assertEquals("2026-09-01", trip.getDate());

        String text = trip.toString();
        assertTrue(text.contains("Renault Master"));
        assertTrue(text.contains("250.50"));
        assertTrue(text.contains("22.50"));
        assertEquals(String.format(Locale.ROOT, "%.2f", 250.5), "250.50");
    }

    @Test
    void constructorRejectsNullBlankAndNonPositiveOrInfiniteValues() {
        assertThrows(NullPointerException.class,
                () -> new PassengerTrip(null, "Водій", 100.0, 10.0, "2026-09-01"));
        assertThrows(NullPointerException.class,
                () -> new PassengerTrip("Авто", null, 100.0, 10.0, "2026-09-01"));
        assertThrows(NullPointerException.class,
                () -> new PassengerTrip("Авто", "Водій", 100.0, 10.0, null));

        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("   ", "Водій", 100.0, 10.0, "2026-09-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Авто", "  ", 100.0, 10.0, "2026-09-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Авто", "Водій", 100.0, 10.0, ""));

        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Авто", "Водій", 0.0, 10.0, "2026-09-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Авто", "Водій", -15.0, 10.0, "2026-09-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Авто", "Водій", 100.0, -1.0, "2026-09-01"));

        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Авто", "Водій", Double.NaN, 10.0, "2026-09-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Авто", "Водій", Double.POSITIVE_INFINITY, 10.0, "2026-09-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Авто", "Водій", 100.0, Double.NEGATIVE_INFINITY, "2026-09-01"));
    }

    @Test
    void fromCsvParsesValidLineAndRejectsMalformedInput() {
        Trip trip = Trip.fromCsv("MAN TGX (ВС5678КМ);Бондаренко Т. В.;600.0;168.0;2026-09-02");
        assertNotNull(trip);
        assertEquals("MAN TGX (ВС5678КМ)", trip.getVehicle());
        assertEquals(600.0, trip.getKm(), 0.0001);

        assertThrows(IllegalArgumentException.class, () -> Trip.fromCsv(""));
        assertThrows(IllegalArgumentException.class, () -> Trip.fromCsv("Авто;Водій;100.0"));
        assertThrows(IllegalArgumentException.class, () -> Trip.fromCsv("Авто;Водій;abc;10.0;2026-09-02"));
    }

    @Test
    void mileageFuelValidatesInvariants() {
        Trip trip = new PassengerTrip("Ford Transit", "Мельник С. П.", 150.0, 13.5, "2026-09-03");
        MileageFuel mf = trip.toMileageFuel();
        assertEquals(150.0, mf.km(), 0.0001);
        assertEquals(13.5, mf.fuelLiters(), 0.0001);

        assertThrows(IllegalArgumentException.class, () -> new MileageFuel(0.0, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new MileageFuel(100.0, -5.0));
    }
}