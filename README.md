# КЗП — Лабораторна робота №5 (Варіант 7: Автопарк)

Реалізовано параметризоване сховище Repository<T>, виняток DataStorageException, анотацію @CsvColumn, рефлексивні експортери CsvExporter<T> та JsonExporter<T>, кешування полів ExportFieldCache, документний парсер CsvParser та round-trip перевірку для TripRecord.

- Перевірка: .\mvnw.cmd clean verify
- Версія: java -jar target\lab01-5.0.0.jar --version
- Експорт: java -jar target\lab01-5.0.0.jar --export-csv out\lab5-trips.csv --export-json out\lab5-trips.json
