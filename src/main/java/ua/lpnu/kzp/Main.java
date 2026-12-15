package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Точка входу до консольної програми аналізу поїздок автопарку (Варіант 7).
 */
public final class Main {

    private static final Path DEFAULT_INPUT = Path.of("data", "input.csv");
    private static final Path DEFAULT_OUTPUT = Path.of("out", "report.txt");

    private Main() {
    }

    /**
     * Запускає обробку аргументів командного рядка, читання даних та формування звіту.
     *
     * @param args аргументи командного рядка: {@code --help}, {@code --version},
     *             {@code --input <шлях>}, {@code --output <шлях>}
     */
    public static void main(String[] args) {
        if (args.length == 1 && "--version".equals(args[0])) {
            System.out.printf("%s%n", BuildInfo.version());
            return;
        }

        Path inputPath = DEFAULT_INPUT;
        Path outputPath = DEFAULT_OUTPUT;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--help" -> {
                    printHelp();
                    return;
                }
                case "--input" -> {
                    if (i + 1 >= args.length) {
                        System.err.printf("Помилка: не вказано шлях після --input%n");
                        return;
                    }
                    inputPath = Path.of(args[++i]);
                }
                case "--output" -> {
                    if (i + 1 >= args.length) {
                        System.err.printf("Помилка: не вказано шлях після --output%n");
                        return;
                    }
                    outputPath = Path.of(args[++i]);
                }
                default -> {
                    System.err.printf("Невідомий аргумент: %s. Використайте --help%n", args[i]);
                    return;
                }
            }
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

    private static void printHelp() {
        System.out.printf("Використання: java -jar lab01-<версія>.jar [опції]%n");
        System.out.printf("Опції:%n");
        System.out.printf("  --help            показати цю довідку%n");
        System.out.printf("  --version         вивести версію програми та номер збірки%n");
        System.out.printf("  --input <файл>    шлях до вхідного CSV (за замовчуванням: data/input.csv)%n");
        System.out.printf("  --output <файл>   шлях до вихідного звіту (за замовчуванням: out/report.txt)%n");
    }
}