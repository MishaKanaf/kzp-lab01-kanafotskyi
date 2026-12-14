package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TripBuilderTest {

    @Test
    void builderCreatesValidImmutableTrip() {
        Trip trip = Trip.builder()
                .vehicle("Renault Master")
                .driver("Бондаренко В.М.")
                .km(200.0)
                .fuelLiters(34.0)
                .date("2026-03-03")
                .build();

        assertEquals("Renault Master", trip.getVehicle());
        assertEquals("Бондаренко В.М.", trip.getDriver());
        assertEquals(200.0, trip.getKm(), 0.0001);
        assertEquals(34.0, trip.getFuelLiters(), 0.0001);
        assertEquals("2026-03-03", trip.getDate());
    }

    @Test
    void builderDoesNotBypassConstructorValidation() {
        assertThrows(NullPointerException.class, () -> Trip.builder()
                .driver("Бондаренко В.М.")
                .km(200.0)
                .fuelLiters(34.0)
                .date("2026-03-03")
                .build());

        assertThrows(IllegalArgumentException.class, () -> Trip.builder()
                .vehicle("Renault Master")
                .driver("Бондаренко В.М.")
                .km(-15.0)
                .fuelLiters(34.0)
                .date("2026-03-03")
                .build());
    }
}