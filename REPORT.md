# Звіт з лабораторної роботи № 4
**Тема:** Потокова обробка даних у Java-проєкті

## 1. Тема, номер і варіант
- **Дисципліна:** Кросплатформні засоби програмування
- **Лабораторна робота:** № 4 («Потокова обробка даних у Java-проєкті»)
- **Варіант:** № 7 — «Автопарк / поїздки»
- **Середовище:** Windows 11, Java 21 (Temurin), Maven Wrapper, GitHub Actions (Linux / Windows / macOS)

## 2. Мета роботи
Замінити основні циклові обчислення в предметній моделі «Автопарк / поїздки» на декларативні запити Java Stream API, зберігши формат CSV-даних, поліморфну ієрархію `Trip`, контрольні показники звіту та зовнішню поведінку програми.

## 3. Стан до і після цієї роботи
У Lab 3 агрегатні показники у `FleetAnalyzer.calculateSummary(List<Trip>)` обчислювалися імперативним циклом `for`. У Lab 4 створено клас чистих запитів `TripQueries`, а `calculateSummary()` переведено на `TripQueries.kmStatistics()` та `mapToDouble(...).sum()`. Цикл розбору CSV у `analyzeLines()` збережено для точної нумерації рядків із помилками.

## 4. Контракт даних
Поліморфна модель успадкована без змін: `sealed abstract class Trip permits PassengerTrip, CargoTrip`, перелік `TripKind { PASSENGER, CARGO }`, валідація інваріантів у конструкторах та поліморфний розрахунок `calculateNormFuelLiters()`.

## 5. П'ять обов'язкових запитів Stream API
1. `filterByKmAbove(trips, thresholdKm)` — `trips.stream().filter(t -> t.getKm() > thresholdKm).toList()` -> `List<Trip>`
2. `vehicleNames(trips)` — `trips.stream().map(Trip::getVehicle).toList()` -> `List<String>`
3. `fuelPer100KmByVehicle(trips)` — `Collectors.groupingBy(Trip::getVehicle, LinkedHashMap::new, Collectors.teeing(...))` -> `Map<String, Double>`
4. `kmStatistics(trips)` — `Collectors.summarizingDouble(Trip::getKm)` -> `DoubleSummaryStatistics`
5. `topTripsByKm(trips, limit)` — `sorted(byKmDescThenDateAsc).limit(limit).toList()` -> `List<Trip>`

## 6. Групування та статистика
- Однорівневе групування `fuelPer100KmByVehicle()` використовує `Collectors.teeing` для точного розрахунку `(sumFuel / sumKm) * 100`.
- Дворівневе групування (завдання із зірочкою) `totalKmByKindAndVehicle()` групує поїздки спочатку за `TripKind` (`EnumMap`), потім за назвою авто (`LinkedHashMap`) із сумуванням пробігу.
- Для порожнього списку `DoubleSummaryStatistics` повертає `count = 0, sum = 0.0, min = +Infinity, max = -Infinity`, що коректно обробляється в `FleetAnalyzer.calculateSummary()`.

## 7. Компаратор
Складений компаратор `Comparator.comparingDouble(Trip::getKm).reversed().thenComparing(t -> LocalDate.parse(t.getDate()))` сортує спочатку за кілометражем за спаданням, а за рівності — за датою за зростанням.

## 8. Optional у пошуку
Метод `findByVehicleAndDate(trips, vehicle, date)` повертає `Optional<Trip>` через `filter(...).findFirst()`: перший знайдений запис за наявності дублікатів або `Optional.empty()` без використання `null`.

## 9. Еквівалентність та результати контрольного набору (data/lab4-stream-input.csv)
- Контрольний файл `data/input.csv` дає ідентичні Lab 3 показники: 3 коректні записи, 1000.00 км, 20.40 л/100км, 600.00 км, 204.40 л.
- На контрольному наборі `data/lab4-stream-input.csv` (6 записів, поріг 100.0 км): `filter` -> 4 поїздки (запис 100.0 км не включено); `kmStatistics` -> `count=6, sum=1430.00, min=80.00, max=600.00, avg=238.33`; `top-5` -> `MAN TGX (600.0)`, `Renault Master 2026-09-01 (250.0)`, `Volvo FH16 2026-09-05 (250.0)`, `Ford Transit (150.0)`, `Renault Master 2026-09-04 (100.0)`.

## 10. Тестування
Виконано 29 тестів JUnit 5 (16 із Lab 1–3 та 13 у `TripQueriesTest`): позитивні, граничні (`km == 100.0`, `limit = 0`, `limit > size`, `limit < 0`), порожні колекції, дублікати, відсутність мутації вхідного списку та еквівалентність із циклом.

## 11. Інфраструктура
`.\mvnw.cmd clean verify` проходить усі 29 тестів, збирає `target/lab01-4.0.0.jar` та завершує SpotBugs із `BugInstance size is 0`. GitHub Actions перевіряє проєкт на Ubuntu, Windows та macOS.

## 12. GitHub Issues і Pull Request
Пов'язано та закрито через PR: `#18`, `#19`, `#20`, `#21`.

## 13. Порівняння реалізацій
Stream API робить логіку фільтрації, проєкції та агрегації декларативною й усуває проміжні акумулятори, проте складні вкладені колектори потребують винесення в окремі іменовані методи з Javadoc.

## 14. Академічна доброчесність
Використано генеративний ШІ як допоміжний інструмент для декомпозиції задач, проектування методів `TripQueries`, підбору граничних тестів і документації; увесь код перевірено локально та в CI автором.

## 15. Відповіді на контрольні питання
1. Потік не зберігає дані, а описує одноразовий конвеєр обчислень над джерелом.
2. Джерело, проміжні операції та кінцева операція.
3. Проміжні операції не виконуються до виклику кінцевої операції.
4. `filter` залишає елементи за умовою `Predicate<T>`.
5. `mapToDouble` повертає примітивний `DoubleStream` без автопакування.
6. `distinct` прибирає дублікати на основі `equals` і `hashCode`.
7. `sorted().limit(N)` сортує все і бере N найкращих; `limit(N).sorted()` бере перші N і сортує лише їх.
8. Кінцева операція запускає обчислення потоку та формує результат.
9. `Collectors.joining` об'єднує рядки з роздільником, префіксом і суфіксом.
10. `groupingBy` групує елементи в `Map` за ключем класифікатора.
11. Через downstream collector `Collectors.summingDouble(...)`.
12. `count`, `sum`, `min`, `max`, `average`.
13. `count=0, sum=0.0, average=0.0, min=+Infinity, max=-Infinity`.
14. Через `Comparator.comparing...().thenComparing(...)`.
15. Бо `reversed()` після `thenComparing` інвертує всі попередні критерії.
16. `Optional` усуває неявне повернення `null` і ризик `NullPointerException`.
17. `orElse` повертає значення за замовчуванням, `orElseThrow` кидає виняток, `ifPresent` виконує дію за наявності.
18. Зовнішня мутація у `forEach` порушує чистоту коду та небезпечна в паралельних потоках.
19. Еквівалентність значень, порядок, порожній вхід, дублікати, межі `limit`, відсутність мутації джерела.
20. Великий обсяг даних, важкі обчислення на елемент, відсутність спільного стану та підтвердження замірами.

## 16. Висновки
Усі вимоги Lab 4 виконано: створено `TripQueries`, оновлено `FleetAnalyzer`, пройдено 29 тестів JUnit 5 та SpotBugs, оновлено документацію та зафіксовано реліз `v4.0.0`.