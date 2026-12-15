package ua.lpnu.kzp;

import java.util.Locale;
import java.util.Objects;

/**
 * Спільний абстрактний запечатаний базовий тип поїздки автопарку (Варіант 7).
 * Визначає спільний стан, перевірку інваріантів, узгоджену рівність та поліморфний розрахунок нормативної витрати пального.
 */
public abstract sealed class Trip permits PassengerTrip, CargoTrip {

    private final String vehicle;
    private final String driver;
    private final double km;
    private final double fuelLiters;
    private final String date;
    private final TripKind kind;

    /**
     * Створює базову поїздку із перевіреними спільними полями.
     *
     * @param vehicle транспортний засіб (не null і не порожній)
     * @param driver водій (не null і не порожній)
     * @param km пробіг у кілометрах (&gt; 0, скінченне число)
     * @param fuelLiters фактична витрата пального в літрах (&gt;= 0, скінченне число)
     * @param date дата поїздки (не null і не порожня)
     * @param kind категорія поїздки (не null)
     */
    protected Trip(String vehicle, String driver, double km, double fuelLiters, String date, TripKind kind) {
        this(
                validateText(vehicle, "vehicle"),
                validateText(driver, "driver"),
                validateKm(km),
                validateFuel(fuelLiters),
                validateText(date, "date"),
                Objects.requireNonNull(kind, "Поле kind не може бути null"),
                true);
    }

    private Trip(
            String vehicle,
            String driver,
            double km,
            double fuelLiters,
            String date,
            TripKind kind,
            boolean validated) {
        this.vehicle = vehicle;
        this.driver = driver;
        this.km = km;
        this.fuelLiters = fuelLiters;
        this.date = date;
        this.kind = kind;
    }

    private static String validateText(String value, String fieldName) {
        Objects.requireNonNull(value, "Поле " + fieldName + " не може бути null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("порожнє обов'язкове текстове поле");
        }
        return value.trim();
    }

    private static double validateKm(double km) {
        if (!Double.isFinite(km) || km <= 0.0) {
            throw new IllegalArgumentException("пробіг має бути > 0, а витрата пального >= 0");
        }
        return km;
    }

    private static double validateFuel(double fuelLiters) {
        if (!Double.isFinite(fuelLiters) || fuelLiters < 0.0) {
            throw new IllegalArgumentException("пробіг має бути > 0, а витрата пального >= 0");
        }
        return fuelLiters;
    }

    /**
     * Створює конкретний підтип {@link Trip} із CSV-рядка.
     * Підтримує базовий 5-польний формат {@code vehicle;driver;km;fuelLiters;date}
     * та розширений 6-польний формат {@code vehicle;driver;km;fuelLiters;date;specificValue}.
     *
     * @param line вхідний рядок CSV
     * @return екземпляр {@link PassengerTrip} або {@link CargoTrip}
     * @throws IllegalArgumentException якщо рядок порожній, має неправильну кількість полів або невалідні значення
     */
    public static Trip fromCsv(String line) {
        Objects.requireNonNull(line, "Рядок не може бути null");
        if (line.isBlank()) {
            throw new IllegalArgumentException("порожній рядок");
        }
        String[] fields = line.split(";", -1);
        if (fields.length != 5 && fields.length != 6) {
            throw new IllegalArgumentException("очікується 5 полів, отримано " + fields.length);
        }
        try {
            String vehicle = fields[0].trim();
            String driver = fields[1].trim();
            double km = Double.parseDouble(fields[2].trim());
            double fuelLiters = Double.parseDouble(fields[3].trim());
            String date = fields[4].trim();

            boolean cargo = isCargoVehicle(vehicle);
            if (fields.length == 6 && !fields[5].trim().isEmpty()) {
                if (cargo) {
                    double tons = Double.parseDouble(fields[5].trim());
                    return new CargoTrip(vehicle, driver, km, fuelLiters, date, tons);
                } else {
                    int passengers = Integer.parseInt(fields[5].trim());
                    return new PassengerTrip(vehicle, driver, km, fuelLiters, date, passengers);
                }
            }

            if (cargo) {
                return new CargoTrip(vehicle, driver, km, fuelLiters, date);
            }
            return new PassengerTrip(vehicle, driver, km, fuelLiters, date);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("числове поле має помилковий формат", ex);
        }
    }

    private static boolean isCargoVehicle(String vehicle) {
        String lower = vehicle.toLowerCase(Locale.ROOT);
        return lower.startsWith("man")
                || lower.startsWith("kamaz")
                || lower.startsWith("scania")
                || lower.startsWith("daf")
                || lower.startsWith("volvo fh")
                || lower.contains("вантаж");
    }

    /**
     * Повертає будівельник для покрокового створення поїздки.
     *
     * @return екземпляр {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Повертає назву або номер транспортного засобу. */
    public final String getVehicle() {
        return vehicle;
    }

    /** Повертає ім'я водія. */
    public final String getDriver() {
        return driver;
    }

    /** Повертає пробіг поїздки в кілометрах. */
    public final double getKm() {
        return km;
    }

    /** Повертає фактичну витрату пального в літрах. */
    public final double getFuelLiters() {
        return fuelLiters;
    }

    /** Повертає дату поїздки. */
    public final String getDate() {
        return date;
    }

    /** Повертає категорію поїздки {@link TripKind}. */
    public final TripKind getKind() {
        return kind;
    }

    /**
     * Поліморфно обчислює нормативну витрату пального (у літрах) для конкретного підтипу поїздки.
     *
     * @return розрахункова нормативна витрата пального в літрах
     */
    public abstract double calculateNormFuelLiters();

    /**
     * Повертає опис специфічного параметра підтипу за допомогою вичерпного pattern matching {@code switch}.
     * Не дублює логіку поліморфного методу {@link #calculateNormFuelLiters()}.
     *
     * @return рядок із характеристикою підтипу
     */
    public final String describeSpecificLoad() {
        return switch (this) {
            case PassengerTrip p -> String.format(Locale.ROOT, "пасажирів: %d", p.getPassengers());
            case CargoTrip c -> String.format(Locale.ROOT, "вантаж: %.2f т", c.getCargoTons());
        };
    }

    /**
     * Повертає допоміжний незмінний запис пробігу та фактичного пального.
     *
     * @return екземпляр {@link MileageFuel}
     */
    public final MileageFuel toMileageFuel() {
        return new MileageFuel(km, fuelLiters);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Trip trip = (Trip) other;
        return Double.compare(trip.km, km) == 0
                && Double.compare(trip.fuelLiters, fuelLiters) == 0
                && vehicle.equals(trip.vehicle)
                && driver.equals(trip.driver)
                && date.equals(trip.date)
                && kind == trip.kind;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), vehicle, driver, km, fuelLiters, date, kind);
    }

    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "%s [%s] (%s, %s): %.2f км, %.2f л (%s)",
                vehicle,
                kind.label(),
                driver,
                date,
                km,
                fuelLiters,
                describeSpecificLoad());
    }

    /**
     * Будівельник для покрокового конструювання {@link Trip} через перевірені конструктори підтипів.
     */
    public static final class Builder {
        private String vehicle;
        private String driver;
        private double km;
        private double fuelLiters;
        private String date;
        private TripKind kind = TripKind.PASSENGER;
        private int passengers = PassengerTrip.DEFAULT_PASSENGERS;
        private double cargoTons = CargoTrip.DEFAULT_CARGO_TONS;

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

        /** Встановлює фактичну витрату пального в літрах. */
        public Builder fuelLiters(double fuelLiters) {
            this.fuelLiters = fuelLiters;
            return this;
        }

        /** Встановлює дату поїздки. */
        public Builder date(String date) {
            this.date = date;
            return this;
        }

        /** Встановлює категорію поїздки. */
        public Builder kind(TripKind kind) {
            this.kind = Objects.requireNonNull(kind, "Поле kind не може бути null");
            return this;
        }

        /** Встановлює кількість пасажирів (для пасажирської поїздки). */
        public Builder passengers(int passengers) {
            this.passengers = passengers;
            this.kind = TripKind.PASSENGER;
            return this;
        }

        /** Встановлює масу вантажу в тоннах (для вантажної поїздки). */
        public Builder cargoTons(double cargoTons) {
            this.cargoTons = cargoTons;
            this.kind = TripKind.CARGO;
            return this;
        }

        /**
         * Створює валідний підтип {@link Trip} відповідно до обраної категорії.
         *
         * @return екземпляр {@link PassengerTrip} або {@link CargoTrip}
         */
        public Trip build() {
            return switch (kind) {
                case PASSENGER -> new PassengerTrip(vehicle, driver, km, fuelLiters, date, passengers);
                case CARGO -> new CargoTrip(vehicle, driver, km, fuelLiters, date, cargoTons);
            };
        }
    }
}