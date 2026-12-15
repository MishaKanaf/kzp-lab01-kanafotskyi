package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TripPolymorphismAndEqualityTest {

    @Test
    void baseValidationRejectsInvalidCommonFieldsInSubtypes() {
        assertThrows(NullPointerException.class,
                () -> new PassengerTrip(null, "Коваленко О. І.", 100.0, 10.0, "2026-09-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("   ", "Коваленко О. І.", 100.0, 10.0, "2026-09-01"));
        assertThrows(IllegalArgumentException.class,
                () -> new CargoTrip("MAN TGX", "Бондаренко Т. В.", -10.0, 20.0, "2026-09-02"));
        assertThrows(IllegalArgumentException.class,
                () -> new CargoTrip("MAN TGX", "Бондаренко Т. В.", Double.NaN, 20.0, "2026-09-02"));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Renault Master", "Коваленко О. І.", 100.0, Double.POSITIVE_INFINITY, "2026-09-01"));
    }

    @Test
    void subtypesValidateSpecificFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Renault Master", "Коваленко О. І.", 100.0, 10.0, "2026-09-01", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new PassengerTrip("Renault Master", "Коваленко О. І.", 100.0, 10.0, "2026-09-01", -3));
        assertThrows(IllegalArgumentException.class,
                () -> new CargoTrip("MAN TGX", "Бондаренко Т. В.", 200.0, 50.0, "2026-09-02", 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> new CargoTrip("MAN TGX", "Бондаренко Т. В.", 200.0, 50.0, "2026-09-02", Double.NaN));
    }

    @Test
    void polymorphicMethodCalculatesFuelDifferentlyForSubtypes() {
        Trip passenger = new PassengerTrip("Renault Master", "Коваленко О. І.", 200.0, 18.0, "2026-09-01", 10);
        Trip cargo = new CargoTrip("MAN TGX", "Бондаренко Т. В.", 200.0, 55.0, "2026-09-02", 12.0);

        assertEquals(TripKind.PASSENGER, passenger.getKind());
        assertEquals("пасажирська", passenger.getKind().label());
        assertEquals(TripKind.CARGO, cargo.getKind());
        assertEquals("вантажна", cargo.getKind().label());

        assertEquals(18.5, passenger.calculateNormFuelLiters(), 0.0001);
        assertEquals(71.6, cargo.calculateNormFuelLiters(), 0.0001);
        assertNotEquals(passenger.calculateNormFuelLiters(), cargo.calculateNormFuelLiters());
    }

    @Test
    void fromCsvCreatesAppropriateSubtypes() {
        Trip passenger = Trip.fromCsv("Renault Master (ВС1234АА);Коваленко О. І.;250.0;22.5;2026-09-01");
        Trip cargo = Trip.fromCsv("MAN TGX (ВС5678КМ);Бондаренко Т. В.;600.0;168.0;2026-09-02");

        assertInstanceOf(PassengerTrip.class, passenger);
        assertInstanceOf(CargoTrip.class, cargo);
        assertTrue(passenger.describeSpecificLoad().contains("пасажирів"));
        assertTrue(cargo.describeSpecificLoad().contains("вантаж"));
    }

    @Test
    void equalsAndHashCodeWorkCorrectlyInHashSet() {
        Trip first = new PassengerTrip("Renault Master", "Коваленко О. І.", 250.0, 22.5, "2026-09-01", 8);
        Trip duplicate = new PassengerTrip("Renault Master", "Коваленко О. І.", 250.0, 22.5, "2026-09-01", 8);
        Trip differentPassengers = new PassengerTrip("Renault Master", "Коваленко О. І.", 250.0, 22.5, "2026-09-01", 12);
        Trip cargoSameBaseFields = new CargoTrip("Renault Master", "Коваленко О. І.", 250.0, 22.5, "2026-09-01", 8.0);

        assertEquals(first, duplicate);
        assertEquals(first.hashCode(), duplicate.hashCode());
        assertNotEquals(first, differentPassengers);
        assertNotEquals(first, cargoSameBaseFields);

        Set<Trip> uniqueTrips = new HashSet<>();
        uniqueTrips.add(first);
        uniqueTrips.add(duplicate);
        uniqueTrips.add(differentPassengers);
        uniqueTrips.add(cargoSameBaseFields);

        assertEquals(3, uniqueTrips.size());
    }

    @Test
    void polymorphicCollectionAggregatesSummaryCorrectly() {
        List<Trip> fleet = List.of(
                new PassengerTrip("Renault Master", "Коваленко О. І.", 250.0, 22.5, "2026-09-01"),
                new CargoTrip("MAN TGX", "Бондаренко Т. В.", 600.0, 168.0, "2026-09-02"),
                new PassengerTrip("Ford Transit", "Мельник С. П.", 150.0, 13.5, "2026-09-03")
        );

        TripSummary summary = FleetAnalyzer.calculateSummary(fleet);
        assertEquals(3, summary.validCount());
        assertEquals(1000.0, summary.totalKm(), 0.0001);
        assertEquals(20.4, summary.avgFuelPer100Km(), 0.0001);
        assertEquals(600.0, summary.maxTripKm(), 0.0001);
        assertTrue(summary.totalNormFuelLiters() > 0.0);
    }

    @Test
    void sealedHierarchyPermitsOnlyPassengerAndCargoTrips() {
        assertTrue(Trip.class.isSealed());
        Class<?>[] permitted = Trip.class.getPermittedSubclasses();
        assertEquals(2, permitted.length);
    }
}