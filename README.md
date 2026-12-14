# Лабораторна робота № 1 — Автопарк і поїздки (Варіант 7)

## Призначення
Консольна Java-програма для читання, валідації та статистичного аналізу записів про поїздки автопарку. Формує підсумковий звіт у консоль та текстовий файл.

## Формат входу (`data/input.csv`)
Кодування: `UTF-8`, роздільник полів: `;`. Один рядок — один запис:
`vehicle;driver;km;fuelLiters;date`
Приклад:
`Renault Master (ВС1234АА);Коваленко О. І.;250.0;22.5;2026-09-01`

## Збірка та запуск
На Windows:
```cmd
mvnw.cmd clean package
java -jar target/lab01-1.0.0.jar --version
java -jar target/lab01-1.0.0.jar --input data/input.csv --output out/report.txt
```
На Linux / macOS замість `mvnw.cmd` використовуйте `./mvnw`.
