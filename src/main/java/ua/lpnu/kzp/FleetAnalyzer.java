package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Аналізатор даних предметної області «Автопарк / поїздки» (Варіант 7).
 * Працює з поліморфною колекцією {@code List<Trip>} без розгалужень за конкретним підтипом.
 */
public final class FleetAnalyzer {

    private FleetAnalyzer() {
    }

    /**
     * Зберігає результат аналізу: обчислені метрики {@link TripSummary} та перелік помилок розбору.
     */
    public static final class AnalysisResult {
        private final TripSummary summary;
        private final List<String> errors;

        /**
         * Створює результат аналізу.
         *
         * @param summary підсумкові показники
         * @param errors список діагностичних повідомлень про пропущені рядки
         */
        public AnalysisResult(TripSummary summary, List<String> errors) {
            this.summary = summary;
            this.errors = Collections.unmodifiableList(new ArrayList<>(errors));
        }

        /** Повертає підсумкові метрики у вигляді record. */
        public TripSummary getSummary() {
            return summary;
        }

        public int getValidCount() {
            return summary.validCount();
        }

        public double getTotalKm() {
            return summary.totalKm();
        }

        public double getAvgFuelPer100Km() {
            return summary.avgFuelPer100Km();
        }

        public double getMaxTripKm() {
            return summary.maxTripKm();
        }

        public double getTotalNormFuelLiters() {
            return summary.totalNormFuelLiters();
        }

        public List<String> getErrors() {
            return errors;
        }
    }

    /**
     * Зчитує файл CSV у кодуванні UTF-8 та перетворює валідні рядки на підтипи {@link Trip}.
     *
     * @param inputPath шлях до вхідного файлу
     * @return результат аналізу з метриками та діагностикою помилок
     * @throws IOException якщо файл не вдається прочитати
     */
    public static AnalysisResult analyze(Path inputPath) throws IOException {
        List<String> lines = Files.readAllLines(inputPath, StandardCharsets.UTF_8);
        return analyzeLines(lines);
    }

    /**
     * Виконує розбір списку CSV-рядків у {@code List<Trip>} та повертає відформатований звіт.
     *
     * @param lines список рядків вхідного файлу
     * @return відформатований текст звіту
     */
    public static String analyzeAndFormat(List<String> lines) {
        return formatReport(analyzeLines(lines));
    }

    /**
     * Виконує розбір списку CSV-рядків у поліморфну колекцію {@code List<Trip>} та обчислює показники.
     *
     * @param lines список рядків вхідного файлу
     * @return результат аналізу
     */
    public static AnalysisResult analyzeLines(List<String> lines) {
        List<Trip> trips = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i);

            if (i == 0 && line.trim().toLowerCase(Locale.ROOT).startsWith("vehicle;driver;")) {
                continue;
            }

            try {
                trips.add(Trip.fromCsv(line));
            } catch (IllegalArgumentException ex) {
                errors.add("Рядок " + lineNumber + ": " + ex.getMessage());
            }
        }

        TripSummary summary = calculateSummary(trips);
        return new AnalysisResult(summary, errors);
    }

    /**
     * Обчислює підсумкові показники на основі поліморфної колекції {@code List<Trip>}.
     * Нормативна витрата пального визначається через поліморфний метод {@link Trip#calculateNormFuelLiters()}.
     *
     * @param trips список валідних об'єктів {@link Trip} різних підтипів
     * @return незмінний {@link TripSummary}
     */
    public static TripSummary calculateSummary(List<Trip> trips) {
        java.util.DoubleSummaryStatistics kmStats = TripQueries.kmStatistics(trips);
        int validCount = (int) kmStats.getCount();
        double totalKm = kmStats.getSum();
        double maxTripKm = validCount > 0 ? kmStats.getMax() : 0.0;

        double totalFuel = trips.stream()
                .mapToDouble(Trip::getFuelLiters)
                .sum();
        double totalNormFuel = trips.stream()
                .mapToDouble(Trip::calculateNormFuelLiters)
                .sum();

        double avgFuelPer100Km = totalKm > 0.0 ? (totalFuel / totalKm) * 100.0 : 0.0;
        return new TripSummary(validCount, totalKm, avgFuelPer100Km, maxTripKm, totalNormFuel);
    }

    /**
     * Формує текстовий звіт із збереженням усіх контрольних показників попередніх робіт.
     *
     * @param result результат аналізу
     * @return відформатований текст звіту
     */
    public static String formatReport(AnalysisResult result) {
        String nl = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        sb.append("=== ЗВІТ: АВТОПАРК — ПОЇЗДКИ ===").append(nl);
        sb.append(String.format(Locale.ROOT, "Коректних записів:          %8d", result.getValidCount())).append(nl);
        sb.append(String.format(Locale.ROOT, "Сумарний кілометраж:        %8.2f км", result.getTotalKm())).append(nl);
        sb.append(String.format(Locale.ROOT, "Середня витрата на 100 км:  %8.2f л/100км", result.getAvgFuelPer100Km())).append(nl);
        sb.append(String.format(Locale.ROOT, "Найбільша поїздка:          %8.2f км", result.getMaxTripKm())).append(nl);
        sb.append(String.format(Locale.ROOT, "Нормативна витрата пального:%8.2f л", result.getTotalNormFuelLiters())).append(nl);

        if (result.getValidCount() == 0) {
            sb.append("Попередження: жодного коректного запису не знайдено.").append(nl);
        }

        sb.append(nl).append("Пропущено рядків із помилками: ").append(result.getErrors().size()).append(nl);
        for (String err : result.getErrors()) {
            sb.append(" - ").append(err).append(nl);
        }
        return sb.toString();
    }
}