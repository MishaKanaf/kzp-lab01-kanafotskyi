package ua.lpnu.kzp;

import java.util.Locale;
import java.util.Objects;

/**
 * Незмінна сутність предметної області «Автопарк і поїздки» (Варіант 7).
 */
public final class Trip {

    private final String vehicle;
    private final String driver;
    private final double km;
    private final double fuelLiters;
    private final String date;

    /**
     * Створює коректний запис про поїздку з перевіркою всіх інваріантів.
     *
     * @param vehicle транспортний засіб (не null і не порожній)
     * @param driver водій (не null і не порожній)
     * @param km пробіг у км (&gt; 0, скінченне число)
     * @param fuelLiters витрата пального у літрах (&gt;= 0, скінченне число)
     * @param date дата у форматі YYYY-MM-DD (не null і не порожня)
     */
    public Trip(String vehicle, String driver, double km, double fuelLiters, String date) {
        Objects.requireNonNull(vehicle, "Поле vehicle не може бути null");
        Objects.requireNonNull(driver, "Поле driver не може бути null");
        Objects.requireNonNull(date, "Поле date не може бути null");

        if (vehicle.isBlank() || driver.isBlank() || date.isBlank()) {
            throw new IllegalArgumentException("порожнє обов'язкове текстове поле");
        }
        if (!Double.isFinite(km) || !Double.isFinite(fuelLiters) || km <= 0.0 || fuelLiters < 0.0) {
            throw new IllegalArgumentException("пробіг має бути > 0, а витрата пального >= 0");
        }

        this.vehicle = vehicle.trim();
        this.driver = driver.trim();
        this.km = km;
        this.fuelLiters = fuelLiters;
        this.date = date.trim();
    }

    /**
     * Створює об'єкт {@link Trip} із CSV-рядка формату {@code vehicle;driver;km;fuelLiters;date}.
     *
     * @param line вхідний рядок CSV
     * @return валідний екземпляр {@link Trip}
     * @throws IllegalArgumentException якщо рядок порожній, має неправильну кількість полів або невалідні значення
     */
    public static Trip fromCsv(String line) {
        Objects.requireNonNull(line, "Рядок не може бути null");
        if (line.isBlank()) {
            throw new IllegalArgumentException("порожній рядок");
        }
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            throw new IllegalArgumentException("очікується 5 полів, отримано " + fields.length);
        }
        try {
            String vehicle = fields[0].trim();
            String driver = fields[1].trim();
            double km = Double.parseDouble(fields[2].trim());
            double fuelLiters = Double.parseDouble(fields[3].trim());
            String date = fields[4].trim();
            return new Trip(vehicle, driver, km, fuelLiters, date);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("числове поле має помилковий формат", ex);
        }
    }

    /**
     * Повертає новий будівельник для покрокового створення {@link Trip}.
     *
     * @return екземпляр {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Повертає назву або номер транспортного засобу. */
    public String getVehicle() {
        return vehicle;
    }

    /** Повертає ім'я водія. */
    public String getDriver() {
        return driver;
    }

    /** Повертає пробіг поїздки в кілометрах. */
    public double getKm() {
        return km;
    }

    /** Повертає витрату пального в літрах. */
    public double getFuelLiters() {
        return fuelLiters;
    }

    /** Повертає дату поїздки. */
    public String getDate() {
        return date;
    }

    /**
     * Повертає допоміжний незмінний запис пробігу та пального.
     *
     * @return {@link MileageFuel} для цієї поїздки
     */
    public MileageFuel toMileageFuel() {
        return new MileageFuel(km, fuelLiters);
    }

    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "%s (%s, %s): %.2f км, %.2f л",
                vehicle,
                driver,
                date,
                km,
                fuelLiters);
    }

    /**
     * Будівельник для зручного конструювання {@link Trip} без обходу інваріантів конструктора.
     */
    public static final class Builder {
        private String vehicle;
        private String driver;
        private double km;
        private double fuelLiters;
        private String date;

        /** Створює порожній будівельник. */
        public Builder() {
        }

        /** Встановлює транспортний засіб. */
        public Builder vehicle(String vehicle) {
            this.vehicle = vehicle;
            return this;
        }

        /** Встановлює водія. */
        public Builder driver(String driver) {
            this.driver = driver;
            return this;
        }

        /** Встановлює пробіг у кілометрах. */
        public Builder km(double km) {
            this.km = km;
            return this;
        }

        /** Встановлює витрату пального в літрах. */
        public Builder fuelLiters(double fuelLiters) {
            this.fuelLiters = fuelLiters;
            return this;
        }

        /** Встановлює дату поїздки. */
        public Builder date(String date) {
            this.date = date;
            return this;
        }

        /**
         * Створює екземпляр {@link Trip} через основний конструктор із перевіркою всіх інваріантів.
         *
         * @return новий валідний об'єкт {@link Trip}
         */
        public Trip build() {
            return new Trip(vehicle, driver, km, fuelLiters, date);
        }
    }
}