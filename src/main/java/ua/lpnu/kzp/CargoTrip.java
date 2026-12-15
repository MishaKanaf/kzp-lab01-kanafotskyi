package ua.lpnu.kzp;

import java.util.Objects;

/**
 * Конкретний підтип поїздки для вантажних перевезень (Варіант 7).
 */
public final class CargoTrip extends Trip {

    /** Стандартна маса вантажу в тоннах за відсутності додаткового поля в CSV. */
    public static final double DEFAULT_CARGO_TONS = 10.0;

    private static final double BASE_CONSUMPTION_PER_KM = 0.25;
    private static final double CARGO_SURCHARGE_PER_TON = 1.80;

    private final double cargoTons;

    /**
     * Створює вантажну поїздку зі стандартною масою вантажу.
     *
     * @param vehicle вантажний транспортний засіб
     * @param driver водій
     * @param km пробіг у км
     * @param fuelLiters фактична витрата пального в літрах
     * @param date дата поїздки
     */
    public CargoTrip(String vehicle, String driver, double km, double fuelLiters, String date) {
        this(vehicle, driver, km, fuelLiters, date, DEFAULT_CARGO_TONS);
    }

    /**
     * Створює вантажну поїздку із заданою масою вантажу.
     *
     * @param vehicle вантажний транспортний засіб
     * @param driver водій
     * @param km пробіг у км
     * @param fuelLiters фактична витрата пального в літрах
     * @param date дата поїздки
     * @param cargoTons маса вантажу в тоннах (&gt; 0, скінченне число)
     */
    public CargoTrip(
            String vehicle,
            String driver,
            double km,
            double fuelLiters,
            String date,
            double cargoTons) {
        super(vehicle, driver, km, fuelLiters, date, TripKind.CARGO);
        if (!Double.isFinite(cargoTons) || cargoTons <= 0.0) {
            throw new IllegalArgumentException("Маса вантажу має бути скінченним числом більшим за 0");
        }
        this.cargoTons = cargoTons;
    }

    /** Повертає масу вантажу в тоннах. */
    public double getCargoTons() {
        return cargoTons;
    }

    /**
     * Обчислює нормативну витрату пального для вантажної поїздки
     * з урахуванням базової витрати фури та надбавки за тоннаж вантажу.
     *
     * @return нормативна витрата пального в літрах
     */
    @Override
    public double calculateNormFuelLiters() {
        return getKm() * BASE_CONSUMPTION_PER_KM + cargoTons * CARGO_SURCHARGE_PER_TON;
    }

    @Override
    public boolean equals(Object other) {
        if (!super.equals(other)) {
            return false;
        }
        CargoTrip that = (CargoTrip) other;
        return Double.compare(that.cargoTons, cargoTons) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), cargoTons);
    }
}