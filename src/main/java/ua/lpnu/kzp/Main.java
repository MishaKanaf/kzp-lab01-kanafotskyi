package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public final class Main {

    private static final Path DEFAULT_INPUT = Path.of("data", "input.csv");
    private static final Path DEFAULT_OUTPUT = Path.of("out", "report.txt");

    private Main() {}

    public static void main(String[] args) {
        if (args.length == 1 && "--version".equals(args[0])) {
            System.out.printf("%s%n", BuildInfo.version());
            return;
        }

        Path inputPath = DEFAULT_INPUT;
        Path outputPath = DEFAULT_OUTPUT;
        Path exportCsvPath = null;
        Path exportJsonPath = null;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--help" -> { printHelp(); return; }
                case "--input" -> {
                    if (i + 1 >= args.length) { System.err.printf("Помилка: не вказано шлях після --input%n"); return; }
                    inputPath = Path.of(args[++i]);
                }
                case "--output" -> {
                    if (i + 1 >= args.length) { System.err.printf("Помилка: не вказано шлях після --output%n"); return; }
                    outputPath = Path.of(args[++i]);
                }
                case "--export-csv" -> {
                    if (i + 1 >= args.length) { System.err.printf("Помилка: не вказано шлях після --export-csv%n"); return; }
                    exportCsvPath = Path.of(args[++i]);
                }
                case "--export-json" -> {
                    if (i + 1 >= args.length) { System.err.printf("Помилка: не вказано шлях після --export-json%n"); return; }
                    exportJsonPath = Path.of(args[++i]);
                }
                default -> {
                    System.err.printf("Невідомий аргумент: %s. Використайте --help%n", args[i]);
                    return;
                }
            }
        }

        if (exportCsvPath != null || exportJsonPath != null) {
            runExport(exportCsvPath, exportJsonPath);
            return;
        }

        if (!Files.exists(inputPath)) {
            System.err.printf("Помилка: вхідний файл не знайдено за шляхом %s%n", inputPath);
            return;
        }

        try {
            List<String> lines = FileReport.readLines(inputPath);
            String report = FleetAnalyzer.analyzeAndFormat(lines);
            System.out.printf("%s", report);
            FileReport.writeReport(outputPath, report);
            System.out.printf("Звіт успішно збережено у файл: %s%n", outputPath);
        } catch (IOException ex) {
            System.err.printf("Помилка вводу-виводу: %s%n", ex.getMessage());
        }
    }

    private static void runExport(Path csvPath, Path jsonPath) {
        Repository<TripRecord> repository = sampleRepository();
        try {
            if (csvPath != null) {
                CsvExporter.write(csvPath, TripRecord.class, repository.all());
                System.out.printf("CSV успішно експортовано у файл: %s%n", csvPath);
            }
            if (jsonPath != null) {
                JsonExporter.write(jsonPath, TripRecord.class, repository.all());
                System.out.printf("JSON успішно експортовано у файл: %s%n", jsonPath);
            }
        } catch (DataStorageException ex) {
            System.err.printf("Помилка експорту даних: %s%n", ex.getMessage());
        }
    }

    static Repository<TripRecord> sampleRepository() {
        Repository<TripRecord> repo = new Repository<>();
        repo.add(new TripRecord("Renault Master (ВС1234АА)", "Коваленко О. І.", LocalDate.of(2026, 9, 1), 250.0, 22.5));
        repo.add(new TripRecord("MAN TGX (ВС5678КМ)", "Бондаренко Т. В.", LocalDate.of(2026, 9, 2), 600.0, 168.0));
        repo.add(new TripRecord("Ford Transit (ВС9012ЕН)", "Мельник С. П.", LocalDate.of(2026, 9, 3), 150.0, 13.5));
        repo.add(new TripRecord("Volvo FH16 (ВС3456ОР)", "Ткаченко В. М.", LocalDate.of(2026, 9, 5), 250.0, 75.0));
        repo.add(new TripRecord("Iveco Daily, \"спецрейс\"\nнічний", "Козак Р. О.", LocalDate.of(2026, 9, 6), 120.0, 12.0));
        return repo;
    }

    private static void printHelp() {
        System.out.printf("Використання: java -jar lab01-<версія>.jar [опції]%n");
        System.out.printf("Опції:%n");
        System.out.printf("  --help                показати цю довідку%n");
        System.out.printf("  --version             вивести версію програми та номер збірки%n");
        System.out.printf("  --input <файл>        шлях до вхідного CSV (за замовчуванням: data/input.csv)%n");
        System.out.printf("  --output <файл>       шлях до вихідного звіту (за замовчуванням: out/report.txt)%n");
        System.out.printf("  --export-csv <файл>   експортувати записи сховища у UTF-8 CSV%n");
        System.out.printf("  --export-json <файл>  експортувати записи сховища у UTF-8 JSON%n");
    }
}