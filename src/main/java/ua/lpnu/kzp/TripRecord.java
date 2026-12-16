package ua.lpnu.kzp;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

public final class TripRecord {

    @CsvColumn("авто")
    private final String vehicle;

    @CsvColumn("водій")
    private final String driver;

    @CsvColumn("дата")
    private final LocalDate date;

    @CsvColumn("кілометраж")
    private final double kilometers;

    @CsvColumn("пальне")
    private final double fuelLiters;

    public TripRecord(String vehicle, String driver, LocalDate date, double kilometers, double fuelLiters) {
        if (vehicle == null || vehicle.isBlank()) {
            throw new IllegalArgumentException("Назва авто не може бути порожньою");
        }
        if (driver == null || driver.isBlank()) {
            throw new IllegalArgumentException("Водій не може бути порожнім");
        }
        if (date == null) {
            throw new IllegalArgumentException("Дата поїздки не може бути null");
        }
        if (!Double.isFinite(kilometers) || kilometers <= 0.0) {
            throw new IllegalArgumentException("Кілометраж має бути скінченним числом > 0");
        }
        if (!Double.isFinite(fuelLiters) || fuelLiters < 0.0) {
            throw new IllegalArgumentException("Витрата пального має бути скінченним числом >= 0");
        }
        this.vehicle = vehicle;
        this.driver = driver;
        this.date = date;
        this.kilometers = kilometers;
        this.fuelLiters = fuelLiters;
    }

    public static TripRecord fromCsv(String line) throws DataStorageException {
        return fromCsvFields(CsvParser.parse(line));
    }

    public static TripRecord fromCsvFields(List<String> fields) throws DataStorageException {
        Objects.requireNonNull(fields, "Список полів не може бути null");
        if (fields.size() != 5) {
            throw new DataStorageException("Очікується 5 CSV-полів для TripRecord, отримано: " + fields.size());
        }
        try {
            return new TripRecord(
                    fields.get(4),
                    fields.get(1),
                    LocalDate.parse(fields.get(0).trim()),
                    Double.parseDouble(fields.get(3).trim()),
                    Double.parseDouble(fields.get(2).trim())
            );
        } catch (DateTimeParseException | NumberFormatException exception) {
            throw new DataStorageException("Помилка розбору числових або календарних полів TripRecord", exception);
        } catch (IllegalArgumentException exception) {
            throw new DataStorageException("Некоректні дані поїздки у CSV-рядку", exception);
        }
    }

    public String vehicle() { return vehicle; }
    public String driver() { return driver; }
    public LocalDate date() { return date; }
    public double kilometers() { return kilometers; }
    public double fuelLiters() { return fuelLiters; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof TripRecord that)) return false;
        return Double.compare(that.kilometers, kilometers) == 0
                && Double.compare(that.fuelLiters, fuelLiters) == 0
                && vehicle.equals(that.vehicle)
                && driver.equals(that.driver)
                && date.equals(that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicle, driver, date, kilometers, fuelLiters);
    }

    @Override
    public String toString() {
        return "TripRecord[vehicle=%s, driver=%s, date=%s, kilometers=%.2f, fuelLiters=%.2f]"
                .formatted(vehicle, driver, date, kilometers, fuelLiters);
    }
}