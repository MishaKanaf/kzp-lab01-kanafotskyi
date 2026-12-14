package ua.lpnu.kzp;

/**
 * Незмінний набір підсумкових показників роботи автопарку.
 *
 * @param validCount кількість коректних записів
 * @param totalKm сумарний кілометраж
 * @param avgFuelPer100Km середня витрата пального на 100 км
 * @param maxTripKm найбільша поїздка
 */
public record TripSummary(
        int validCount,
        double totalKm,
        double avgFuelPer100Km,
        double maxTripKm) {

    /**
     * Перевіряє інваріанти підсумкових метрик.
     */
    public TripSummary {
        if (validCount < 0
                || !Double.isFinite(totalKm) || totalKm < 0.0
                || !Double.isFinite(avgFuelPer100Km) || avgFuelPer100Km < 0.0
                || !Double.isFinite(maxTripKm) || maxTripKm < 0.0) {
            throw new IllegalArgumentException("Підсумкові показники не можуть бути від'ємними або нескінченними");
        }
    }
}