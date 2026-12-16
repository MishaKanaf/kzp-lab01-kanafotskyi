package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TripStorageAndCsvTest {

    @TempDir
    Path tempDir;

    static class BaseAnnotatedRecord {
        @CsvColumn("базовий_код")
        private final String baseCode;
        BaseAnnotatedRecord(String baseCode) { this.baseCode = baseCode; }
    }

    static final class ChildAnnotatedRecord extends BaseAnnotatedRecord {
        @CsvColumn("додаткова_назва")
        private final String childTitle;
        ChildAnnotatedRecord(String baseCode, String childTitle) { super(baseCode); this.childTitle = childTitle; }
    }

    static final class UnannotatedRecord {
        private final String raw = "test";
    }

    @Test
    void repositoryStoresItemsReturnsImmutableSnapshotAndFindsByPredicate() {
        Repository<TripRecord> repo = new Repository<>();
        TripRecord t1 = new TripRecord("Renault Master", "Коваленко О. І.", LocalDate.of(2026, 9, 1), 250.0, 22.5);
        TripRecord t2 = new TripRecord("MAN TGX", "Бондаренко Т. В.", LocalDate.of(2026, 9, 2), 600.0, 168.0);
        repo.add(t1);
        repo.add(t2);

        List<TripRecord> snapshot = repo.all();
        assertEquals(2, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(t1));
        assertThrows(NullPointerException.class, () -> repo.add(null));
        assertEquals(List.of(t2), repo.find(trip -> trip.kilometers() > 300.0));
    }

    @Test
    void exportAndRoundTripPreserveFiveTripsWithCommaQuotesAndMultiline() throws Exception {
        List<TripRecord> original = Main.sampleRepository().all();
        Path csvFile = tempDir.resolve("trips.csv");
        CsvExporter.write(csvFile, TripRecord.class, original);

        String rawCsv = Files.readString(csvFile, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(rawCsv);

        assertEquals(6, rows.size());
        assertEquals(List.of("дата", "водій", "пальне", "кілометраж", "авто"), rows.get(0));
        assertTrue(rawCsv.contains("\"Iveco Daily, \"\"спецрейс\"\"\nнічний\""));

        List<TripRecord> restored = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            restored.add(TripRecord.fromCsvFields(rows.get(i)));
        }
        assertEquals(original, restored);
    }

    @Test
    void handlesEmptyExportAndEmptyCsvDocument() throws Exception {
        Path emptyExport = tempDir.resolve("empty-export.csv");
        CsvExporter.write(emptyExport, TripRecord.class, List.of());
        List<List<String>> rows = CsvParser.read(emptyExport);
        assertEquals(1, rows.size());
        assertEquals(List.of("дата", "водій", "пальне", "кілометраж", "авто"), rows.get(0));
        assertEquals(List.of(), CsvParser.parseDocument(""));
    }

    @Test
    void validatesInvalidCsvLinesModelConstraintsAndCauses() {
        assertThrows(IllegalArgumentException.class, () -> new TripRecord(" ", "Водій", LocalDate.now(), 100.0, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new TripRecord("Авто", "Водій", LocalDate.now(), Double.NaN, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new TripRecord("Авто", "Водій", LocalDate.now(), 100.0, Double.POSITIVE_INFINITY));
        assertThrows(DataStorageException.class, () -> TripRecord.fromCsv("2026-09-01,Водій,10.0"));

        DataStorageException badNumber = assertThrows(DataStorageException.class,
                () -> TripRecord.fromCsv("2026-09-01,Водій,не_число,100.0,Авто"));
        assertInstanceOf(NumberFormatException.class, badNumber.getCause());

        DataStorageException badDate = assertThrows(DataStorageException.class,
                () -> TripRecord.fromCsv("2026-99-99,Водій,10.0,100.0,Авто"));
        assertInstanceOf(Exception.class, badDate.getCause());

        assertThrows(DataStorageException.class, () -> CsvParser.parseDocument("2026-09-01,\"Незакриті лапки,10.0,100.0,Авто"));
        assertThrows(DataStorageException.class, () -> CsvParser.parseDocument("2026-09-01,\"Лапки\"зайве,10.0,100.0,Авто"));
        assertThrows(DataStorageException.class, () -> CsvExporter.write(tempDir.resolve("no-ann.csv"), UnannotatedRecord.class, List.of()));
    }

    @Test
    void wrapsMissingOrDirectoryIoErrorsWithCause() throws Exception {
        DataStorageException readEx = assertThrows(DataStorageException.class, () -> CsvParser.read(tempDir.resolve("missing.csv")));
        assertInstanceOf(IOException.class, readEx.getCause());

        Path dir = tempDir.resolve("dir-target");
        Files.createDirectory(dir);
        DataStorageException writeEx = assertThrows(DataStorageException.class, () -> CsvExporter.write(dir, TripRecord.class, List.of()));
        assertInstanceOf(IOException.class, writeEx.getCause());
    }

    @Test
    void supportsJsonExportInheritedColumnsAndReflectionCache() throws Exception {
        Path jsonFile = tempDir.resolve("trips.json");
        List<TripRecord> records = Main.sampleRepository().all();
        JsonExporter.write(jsonFile, TripRecord.class, records);

        String json = Files.readString(jsonFile, StandardCharsets.UTF_8);
        assertTrue(json.contains("\"авто\": \"Renault Master (ВС1234АА)\""));
        assertTrue(json.contains("\"кілометраж\": 600.0"));

        Path inheritedCsv = tempDir.resolve("inherited.csv");
        CsvExporter.write(inheritedCsv, ChildAnnotatedRecord.class, List.of(new ChildAnnotatedRecord("C-01", "Тест")));
        List<List<String>> inheritedRows = CsvParser.read(inheritedCsv);
        assertEquals(List.of("базовий_код", "додаткова_назва"), inheritedRows.get(0));
        assertEquals(List.of("C-01", "Тест"), inheritedRows.get(1));

        ExportFieldCache.clear();
        List<TripRecord> bulk = new ArrayList<>();
        for (int i = 0; i < 200; i++) bulk.add(records.get(i % records.size()));

        Path benchUncached = tempDir.resolve("bench-uncached.csv");
        Path benchCached = tempDir.resolve("bench-cached.csv");

        long t1 = System.nanoTime();
        for (int i = 0; i < 25; i++) CsvExporter.write(benchUncached, TripRecord.class, bulk, false);
        long uncachedNs = System.nanoTime() - t1;

        long t2 = System.nanoTime();
        for (int i = 0; i < 25; i++) CsvExporter.write(benchCached, TripRecord.class, bulk, true);
        long cachedNs = System.nanoTime() - t2;

        assertTrue(uncachedNs > 0 && cachedNs > 0);
        assertEquals(Files.readString(benchUncached, StandardCharsets.UTF_8), Files.readString(benchCached, StandardCharsets.UTF_8));
    }
}