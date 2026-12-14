package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Виконує розбір, валідацію записів автопарку та обчислення статистичних показників.
 */
public final class FleetAnalyzer {

    private static final int EXPECTED_FIELDS = 5;

    private FleetAnalyzer() {
    }

    /**
     * Обробляє список рядків CSV-файла та формує текстовий звіт для Варіанта 7.
     *
     * @param lines список рядків з вхідного файла
     * @return відформатований звіт із показниками та переліком виявлених помилок
     */
    public static String analyzeAndFormat(List<String> lines) {
        List<String> errors = new ArrayList<>();
        int validCount = 0;
        double totalKm = 0.0;
        double totalFuel = 0.0;
        double maxTripKm = 0.0;

        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String rawLine = lines.get(i);

            if (rawLine == null || rawLine.isBlank()) {
                errors.add("Рядок %d: порожній рядок".formatted(lineNumber));
                continue;
            }

            String[] fields = rawLine.split(";", -1);
            if (fields.length != EXPECTED_FIELDS) {
                errors.add("Рядок %d: очікується %d полів, отримано %d"
                        .formatted(lineNumber, EXPECTED_FIELDS, fields.length));
                continue;
            }

            String vehicle = fields[0].trim();
            String driver = fields[1].trim();
            String kmStr = fields[2].trim();
            String fuelStr = fields[3].trim();
            String date = fields[4].trim();

            if (vehicle.isEmpty() || driver.isEmpty() || date.isEmpty()) {
                errors.add("Рядок %d: порожнє обов'язкове текстове поле (авто, водій або дата)"
                        .formatted(lineNumber));
                continue;
            }

            try {
                double km = Double.parseDouble(kmStr);
                double fuelLiters = Double.parseDouble(fuelStr);

                if (Double.isNaN(km) || Double.isInfinite(km)
                        || Double.isNaN(fuelLiters) || Double.isInfinite(fuelLiters)) {
                    errors.add("Рядок %d: некоректне числове значення (NaN або Infinity)"
                            .formatted(lineNumber));
                    continue;
                }

                if (km <= 0 || fuelLiters < 0) {
                    errors.add("Рядок %d: пробіг має бути > 0, а витрата пального >= 0"
                            .formatted(lineNumber));
                    continue;
                }

                validCount++;
                totalKm += km;
                totalFuel += fuelLiters;
                if (km > maxTripKm) {
                    maxTripKm = km;
                }
            } catch (NumberFormatException ex) {
                errors.add("Рядок %d: числове поле має помилковий формат".formatted(lineNumber));
            }
        }

        double avgConsumptionPer100Km = (totalKm > 0.0) ? (totalFuel / totalKm) * 100.0 : 0.0;

        return buildReport(validCount, totalKm, avgConsumptionPer100Km, maxTripKm, errors);
    }

    private static String buildReport(int validCount,
                                      double totalKm,
                                      double avgConsumption,
                                      double maxTripKm,
                                      List<String> errors) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "=== ЗВІТ: АВТОПАРК І ПОЇЗДКИ ===%n"));
        sb.append(String.format(Locale.ROOT, "%-32s %12d%n", "Коректних записів:", validCount));
        sb.append(String.format(Locale.ROOT, "%-32s %12.2f км%n", "Сумарний кілометраж:", totalKm));
        sb.append(String.format(Locale.ROOT, "%-32s %12.2f л/100км%n", "Середня витрата на 100 км:", avgConsumption));
        sb.append(String.format(Locale.ROOT, "%-32s %12.2f км%n", "Найбільша поїздка:", maxTripKm));

        if (validCount == 0) {
            sb.append(String.format(Locale.ROOT, "Попередження: жодного коректного запису не знайдено.%n"));
        }

        sb.append(String.format(Locale.ROOT, "%nПропущено рядків із помилками: %d%n", errors.size()));
        for (String err : errors) {
            sb.append(String.format(Locale.ROOT, " - %s%n", err));
        }
        return sb.toString();
    }
}
