package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import org.junit.jupiter.api.Test;

class FleetAnalyzerTest {

    @Test
    void validRecordsCalculateMetricsCorrectly() {
        List<String> lines = List.of(
                "Renault Master (ВС1234АА);Коваленко О. І.;200.0;20.0;2026-09-01",
                "MAN TGX (ВС5678КМ);Бондаренко Т. В.;300.0;40.0;2026-09-02"
        );
        String report = FleetAnalyzer.analyzeAndFormat(lines);

        assertTrue(report.contains("Коректних записів:") && report.contains(" 2"));
        assertTrue(report.contains("Сумарний кілометраж:") && report.contains("500.00 км"));
        assertTrue(report.contains("Середня витрата на 100 км:") && report.contains("12.00 л/100км"));
        assertTrue(report.contains("Найбільша поїздка:") && report.contains("300.00 км"));
        assertTrue(report.contains("Пропущено рядків із помилками: 0"));
    }

    @Test
    void invalidRowsAreReportedWithoutCrashing() {
        List<String> lines = List.of(
                "",
                "Авто;Водій;100.0",
                ";Водій;100.0;10.0;2026-09-01",
                "Авто;Водій;-50.0;10.0;2026-09-01",
                "Авто;Водій;abc;10.0;2026-09-01"
        );
        String report = FleetAnalyzer.analyzeAndFormat(lines);

        assertTrue(report.contains("Коректних записів:") && report.contains(" 0"));
        assertTrue(report.contains("Попередження: жодного коректного запису не знайдено."));
        assertTrue(report.contains("Пропущено рядків із помилками: 5"));
        assertTrue(report.contains("Рядок 1: порожній рядок"));
        assertTrue(report.contains("Рядок 2: очікується 5 полів"));
        assertTrue(report.contains("Рядок 3: порожнє обов'язкове текстове поле"));
        assertTrue(report.contains("Рядок 4: пробіг має бути > 0"));
        assertTrue(report.contains("Рядок 5: числове поле має помилковий формат"));
    }

    @Test
    void versionContainsProjectVersionAndBuildNumber() {
        String version = BuildInfo.version();
        assertTrue(version.matches("\\d+\\.\\d+\\.\\d+\\+\\w+"),
                "Неочікуваний формат версії: %s".formatted(version));
    }
}