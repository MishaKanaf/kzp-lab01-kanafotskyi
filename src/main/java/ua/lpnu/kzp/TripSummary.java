package ua.lpnu.kzp;

/**
 * Незмінний набір підсумкових показників роботи автопарку.
 *
 * @param validCount кількість коректних записів
 * @param totalKm сумарний кілометраж
 * @param avgFuelPer100Km середня фактична витрата пального на 100 км
 * @param maxTripKm найбільша поїздка
 * @param totalNormFuelLiters сумарна нормативна витрата пального (обчислена поліморфно)
 */
public record TripSummary(
        int validCount,
        double totalKm,
        double avgFuelPer100Km,
        double maxTripKm,
        double totalNormFuelLiters) {

    /**
     * Перевіряє інваріанти підсумкових метрик.
     */
    public TripSummary {
        if (validCount < 0
                || !Double.isFinite(totalKm) || totalKm < 0.0
                || !Double.isFinite(avgFuelPer100Km) || avgFuelPer100Km < 0.0
                || !Double.isFinite(maxTripKm) || maxTripKm < 0.0
                || !Double.isFinite(totalNormFuelLiters) || totalNormFuelLiters < 0.0) {
            throw new IllegalArgumentException("Підсумкові показники не можуть бути від'ємними або нескінченними");
        }
    }

    /**
     * Зворотньо сумісний конструктор для викликів із лабораторної роботи №2.
     */
    public TripSummary(int validCount, double totalKm, double avgFuelPer100Km, double maxTripKm) {
        this(validCount, totalKm, avgFuelPer100Km, maxTripKm, 0.0);
    }
}