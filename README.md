# Кросплатформні засоби програмування — Лабораторна робота №4

**Студент:** Канафоцький М. (група КІ-303)
**Варіант:** № 7 — «Автопарк / поїздки»
**Версія:** `4.0.0`

## Опис проєкту
Консольний Java 21 застосунок для аналізу поїздок автопарку (`PassengerTrip`, `CargoTrip`, `TripKind`) із використанням **Java Stream API** (`TripQueries`), модульних тестів **JUnit 5** (29 тестів), статичного аналізу **SpotBugs** та складання виконуваного JAR через **Maven Shade Plugin**.

## Реалізовані потокові запити (`TripQueries`)
1. `filterByKmAbove(trips, thresholdKm)` (`filter`) — відбір поїздок із кілометражем суворо понад поріг (`km > thresholdKm`).
2. `vehicleNames(trips)` (`map`) — перетворення колекції поїздок у список назв транспортних засобів.
3. `fuelPer100KmByVehicle(trips)` (`groupingBy` + `teeing`) — фактична витрата пального на 100 км за кожним авто.
4. `kmStatistics(trips)` (`summarizingDouble`) — зведена статистика кілометражу (`count`, `sum`, `min`, `max`, `average`).
5. `topTripsByKm(trips, limit)` (`sorted` + `limit`) — вибір перших N поїздок за кілометражем за спаданням, а за рівності — за датою (`LocalDate`) за зростанням.
6. `findByVehicleAndDate(trips, vehicle, date)` (`filter` + `findFirst`) — безпечний пошук першого запису з поверненням `Optional<Trip>`.
7. `totalKmByKindAndVehicle(trips)` *(завдання із зірочкою)* — дворівневе групування `groupingBy` (`TripKind` -> `vehicle` -> сума км).

## Збірка та запуск
```bash
./mvnw clean verify      # Linux / macOS
.\mvnw.cmd clean verify  # Windows
java -jar target/lab01-4.0.0.jar --version
java -jar target/lab01-4.0.0.jar --input data/input.csv --output out/report-lab4.txt
```