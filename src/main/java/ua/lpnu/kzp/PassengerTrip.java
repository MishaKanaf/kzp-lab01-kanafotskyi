package ua.lpnu.kzp;

import java.util.Objects;

/**
 * Конкретний підтип поїздки для пасажирських перевезень (Варіант 7).
 */
public final class PassengerTrip extends Trip {

    /** Стандартна кількість пасажирів за відсутності додаткового поля в CSV. */
    public static final int DEFAULT_PASSENGERS = 8;

    private static final double BASE_CONSUMPTION_PER_KM = 0.085;
    private static final double PASSENGER_SURCHARGE_PER_PERSON = 0.15;

    private final int passengers;

    /**
     * Створює пасажирську поїздку зі стандартною кількістю пасажирів.
     *
     * @param vehicle транспортний засіб
     * @param driver водій
     * @param km пробіг у км
     * @param fuelLiters фактична витрата пального в літрах
     * @param date дата поїздки
     */
    public PassengerTrip(String vehicle, String driver, double km, double fuelLiters, String date) {
        this(vehicle, driver, km, fuelLiters, date, DEFAULT_PASSENGERS);
    }

    /**
     * Створює пасажирську поїздку із заданою кількістю пасажирів.
     *
     * @param vehicle транспортний засіб
     * @param driver водій
     * @param km пробіг у км
     * @param fuelLiters фактична витрата пального в літрах
     * @param date дата поїздки
     * @param passengers кількість пасажирів (&gt; 0)
     */
    public PassengerTrip(
            String vehicle,
            String driver,
            double km,
            double fuelLiters,
            String date,
            int passengers) {
        super(vehicle, driver, km, fuelLiters, date, TripKind.PASSENGER);
        if (passengers <= 0) {
            throw new IllegalArgumentException("Кількість пасажирів має бути більшою за 0");
        }
        this.passengers = passengers;
    }

    /** Повертає кількість пасажирів у поїздці. */
    public int getPassengers() {
        return passengers;
    }

    /**
     * Обчислює нормативну витрату пального для пасажирської поїздки
     * з урахуванням базового тарифу на кілометр та надбавки за пасажирів.
     *
     * @return нормативна витрата пального в літрах
     */
    @Override
    public double calculateNormFuelLiters() {
        return getKm() * BASE_CONSUMPTION_PER_KM + passengers * PASSENGER_SURCHARGE_PER_PERSON;
    }

    @Override
    public boolean equals(Object other) {
        if (!super.equals(other)) {
            return false;
        }
        PassengerTrip that = (PassengerTrip) other;
        return passengers == that.passengers;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), passengers);
    }
}