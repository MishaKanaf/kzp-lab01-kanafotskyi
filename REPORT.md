# Звіт до лабораторної роботи №5 (Варіант 7)

- Repository<T>: add(), all() (незмінний знімок), find(Predicate<? super T>).
- DataStorageException: checked exception із збереженням cause.
- @CsvColumn: RUNTIME/FIELD метадані; порядок колонок: дата,водій,пальне,кілометраж,авто.
- CsvExporter<T> та JsonExporter<T> (інтерфейс Exporter<T>): рефлексія з кешем ExportFieldCache (підтримка superclass) та явним UTF-8.
- CsvParser: документний парсер із підтримкою ком, лапок та multiline.
- Перевірка: JUnit 5 тести та SpotBugs (0 дефектів) проходять локально та в GitHub Actions (Ubuntu, Windows, macOS).
