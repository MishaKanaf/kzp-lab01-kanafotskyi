package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Модульні тести для потокових запитів {@link TripQueries} (Варіант 7).
 */
class TripQueriesTest {

    private static List<Trip> sampleTrips() {
        return List.of(
                new PassengerTrip("Renault Master (ВС1234АА)", "Коваленко О. І.", 250.0, 22.5, "2026-09-01"),
                new CargoTrip("MAN TGX (ВС5678КМ)", "Бондаренко Т. В.", 600.0, 168.0, "2026-09-02"),
                new PassengerTrip("Ford Transit (ВС9012ЕН)", "Мельник С. П.", 150.0, 13.5, "2026-09-03"),
                new CargoTrip("Volvo FH16 (ВС3456ОР)", "Ткаченко В. М.", 250.0, 75.0, "2026-09-05"),
                new PassengerTrip("Renault Master (ВС1234АА)", "Шевченко Д. А.", 100.0, 9.5, "2026-09-04"),
                new PassengerTrip("Iveco Daily (ВС7890СТ)", "Козак Р. О.", 80.0, 8.0, "2026-09-06"));
    }

    @Test
    void filtersTripsStrictlyAboveThreshold() {
        List<Trip> trips = sampleTrips();
        List<Trip> filtered = TripQueries.filterByKmAbove(trips, 100.0);

        assertEquals(4, filtered.size());
        assertEquals(List.of(250.0, 600.0, 150.0, 250.0),
                filtered.stream().map(Trip::getKm).toList());
    }

    @Test
    void rejectsNegativeThresholdInFilter() {
        List<Trip> trips = sampleTrips();
        assertThrows(IllegalArgumentException.class, () -> TripQueries.filterByKmAbove(trips, -1.0));
    }

    @Test
    void mapsVehicleNamesPreservingOrderAndDuplicates() {
        List<String> names = TripQueries.vehicleNames(sampleTrips());
        assertEquals(List.of(
                "Renault Master (ВС1234АА)",
                "MAN TGX (ВС5678КМ)",
                "Ford Transit (ВС9012ЕН)",
                "Volvo FH16 (ВС3456ОР)",
                "Renault Master (ВС1234АА)",
                "Iveco Daily (ВС7890СТ)"), names);
    }

    @Test
    void groupsFuelConsumptionPer100KmByVehicle() {
        Map<String, Double> grouped = TripQueries.fuelPer100KmByVehicle(sampleTrips());

        assertEquals(5, grouped.size());
        assertEquals((32.0 / 350.0) * 100.0, grouped.get("Renault Master (ВС1234АА)"), 1e-6);
        assertEquals(28.0, grouped.get("MAN TGX (ВС5678КМ)"), 1e-6);
        assertEquals(9.0, grouped.get("Ford Transit (ВС9012ЕН)"), 1e-6);
        assertEquals(30.0, grouped.get("Volvo FH16 (ВС3456ОР)"), 1e-6);
        assertEquals(10.0, grouped.get("Iveco Daily (ВС7890СТ)"), 1e-6);
    }

    @Test
    void calculatesKmSummaryStatistics() {
        DoubleSummaryStatistics stats = TripQueries.kmStatistics(sampleTrips());

        assertEquals(6, stats.getCount());
        assertEquals(1430.0, stats.getSum(), 1e-6);
        assertEquals(80.0, stats.getMin(), 1e-6);
        assertEquals(600.0, stats.getMax(), 1e-6);
        assertEquals(1430.0 / 6.0, stats.getAverage(), 1e-6);
    }

    @Test
    void ordersTopTripsByKmDescendingThenDateAscending() {
        List<Trip> top5 = TripQueries.topTripsByKm(sampleTrips(), 5);

        assertEquals(5, top5.size());
        assertEquals("MAN TGX (ВС5678КМ)", top5.get(0).getVehicle());
        assertEquals("Renault Master (ВС1234АА)", top5.get(1).getVehicle());
        assertEquals("2026-09-01", top5.get(1).getDate());
        assertEquals("Volvo FH16 (ВС3456ОР)", top5.get(2).getVehicle());
        assertEquals("2026-09-05", top5.get(2).getDate());
        assertEquals("Ford Transit (ВС9012ЕН)", top5.get(3).getVehicle());
        assertEquals("Renault Master (ВС1234АА)", top5.get(4).getVehicle());
        assertEquals("2026-09-04", top5.get(4).getDate());
    }

    @Test
    void handlesTopLimitBoundaries() {
        List<Trip> trips = sampleTrips();
        assertEquals(List.of(), TripQueries.topTripsByKm(trips, 0));
        assertEquals(6, TripQueries.topTripsByKm(trips, 20).size());
        assertThrows(IllegalArgumentException.class, () -> TripQueries.topTripsByKm(trips, -1));
    }

    @Test
    void findsTripByVehicleAndDateWithOptional() {
        List<Trip> trips = List.of(
                new PassengerTrip("Renault Master (ВС1234АА)", "Коваленко О. І.", 250.0, 22.5, "2026-09-01"),
                new PassengerTrip("Renault Master (ВС1234АА)", "Дубль Водій", 300.0, 27.0, "2026-09-01"));

        Optional<Trip> found = TripQueries.findByVehicleAndDate(trips, "Renault Master (ВС1234АА)", "2026-09-01");
        assertTrue(found.isPresent());
        assertEquals("Коваленко О. І.", found.get().getDriver());

        Optional<Trip> missing = TripQueries.findByVehicleAndDate(trips, "Unknown Bus", "2026-09-01");
        assertTrue(missing.isEmpty());
    }

    @Test
    void groupsTotalKmByKindAndVehicleTwoLevel() {
        Map<TripKind, Map<String, Double>> nested = TripQueries.totalKmByKindAndVehicle(sampleTrips());

        assertEquals(2, nested.size());
        assertEquals(350.0, nested.get(TripKind.PASSENGER).get("Renault Master (ВС1234АА)"), 1e-6);
        assertEquals(150.0, nested.get(TripKind.PASSENGER).get("Ford Transit (ВС9012ЕН)"), 1e-6);
        assertEquals(80.0, nested.get(TripKind.PASSENGER).get("Iveco Daily (ВС7890СТ)"), 1e-6);
        assertEquals(600.0, nested.get(TripKind.CARGO).get("MAN TGX (ВС5678КМ)"), 1e-6);
        assertEquals(250.0, nested.get(TripKind.CARGO).get("Volvo FH16 (ВС3456ОР)"), 1e-6);
    }

    @Test
    void streamSummaryMatchesLegacyLoop() {
        List<Trip> trips = sampleTrips();
        double legacyTotalKm = 0.0;
        double legacyTotalFuel = 0.0;
        double legacyMaxKm = 0.0;
        double legacyNormFuel = 0.0;

        for (Trip trip : trips) {
            legacyTotalKm += trip.getKm();
            legacyTotalFuel += trip.getFuelLiters();
            legacyNormFuel += trip.calculateNormFuelLiters();
            if (trip.getKm() > legacyMaxKm) {
                legacyMaxKm = trip.getKm();
            }
        }
        double legacyAvgFuel = (legacyTotalFuel / legacyTotalKm) * 100.0;

        TripSummary summary = FleetAnalyzer.calculateSummary(trips);
        assertEquals(trips.size(), summary.validCount());
        assertEquals(legacyTotalKm, summary.totalKm(), 1e-6);
        assertEquals(legacyAvgFuel, summary.avgFuelPer100Km(), 1e-6);
        assertEquals(legacyMaxKm, summary.maxTripKm(), 1e-6);
        assertEquals(legacyNormFuel, summary.totalNormFuelLiters(), 1e-6);
    }

    @Test
    void queriesDoNotMutateInputCollection() {
        List<Trip> mutableTrips = new ArrayList<>(sampleTrips());
        List<Trip> snapshot = List.copyOf(mutableTrips);

        TripQueries.filterByKmAbove(mutableTrips, 100.0);
        TripQueries.vehicleNames(mutableTrips);
        TripQueries.fuelPer100KmByVehicle(mutableTrips);
        TripQueries.kmStatistics(mutableTrips);
        TripQueries.topTripsByKm(mutableTrips, 3);
        TripQueries.findByVehicleAndDate(mutableTrips, "MAN TGX (ВС5678КМ)", "2026-09-02");
        TripQueries.totalKmByKindAndVehicle(mutableTrips);

        assertEquals(snapshot, mutableTrips);
    }

    @Test
    void handlesEmptyCollectionAcrossAllQueries() {
        List<Trip> empty = List.of();

        assertTrue(TripQueries.filterByKmAbove(empty, 100.0).isEmpty());
        assertTrue(TripQueries.vehicleNames(empty).isEmpty());
        assertTrue(TripQueries.fuelPer100KmByVehicle(empty).isEmpty());

        DoubleSummaryStatistics stats = TripQueries.kmStatistics(empty);
        assertEquals(0, stats.getCount());
        assertEquals(0.0, stats.getSum());
        assertEquals(Double.POSITIVE_INFINITY, stats.getMin());
        assertEquals(Double.NEGATIVE_INFINITY, stats.getMax());

        assertTrue(TripQueries.topTripsByKm(empty, 5).isEmpty());
        assertTrue(TripQueries.findByVehicleAndDate(empty, "Any", "2026-09-01").isEmpty());
        assertTrue(TripQueries.totalKmByKindAndVehicle(empty).isEmpty());
    }

    @Test
    void parsesLab4StreamInputFileAndRunsQueries() throws IOException {
        Path csvPath = Path.of("data", "lab4-stream-input.csv");
        List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
        List<Trip> trips = lines.stream()
                .skip(1)
                .filter(line -> !line.isBlank())
                .map(Trip::fromCsv)
                .toList();

        assertEquals(6, trips.size());
        assertEquals(4, TripQueries.filterByKmAbove(trips, TripQueries.DEFAULT_DISTANCE_THRESHOLD_KM).size());
        assertEquals(5, TripQueries.topTripsByKm(trips, 5).size());
    }
}