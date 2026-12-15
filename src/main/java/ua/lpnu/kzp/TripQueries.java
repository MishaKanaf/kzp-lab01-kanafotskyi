package ua.lpnu.kzp;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Набір чистих потокових запитів Stream API для предметної області «Автопарк / поїздки» (Варіант 7).
 * Працює зі спільним поліморфним типом {@link Trip} без ручних циклів і перевірок конкретного підтипу.
 */
public final class TripQueries {

    /** Стандартний поріг кілометражу для фільтрації далеких поїздок (100 км). */
    public static final double DEFAULT_DISTANCE_THRESHOLD_KM = 100.0;

    private TripQueries() {
    }

    /**
     * Запит 1 ({@code filter}): відбирає поїздки, кілометраж яких суворо перевищує заданий поріг.
     *
     * @param trips колекція поїздок
     * @param thresholdKm поріг кілометражу у км (має бути скінченним числом &gt;= 0)
     * @return незмінний список поїздок із {@code km > thresholdKm} у початковому порядку
     */
    public static List<Trip> filterByKmAbove(List<Trip> trips, double thresholdKm) {
        if (!Double.isFinite(thresholdKm) || thresholdKm < 0.0) {
            throw new IllegalArgumentException("Поріг кілометражу має бути скінченним числом >= 0");
        }
        return streamOf(trips)
                .filter(trip -> trip.getKm() > thresholdKm)
                .toList();
    }

    /**
     * Запит 2 ({@code map}): перетворює список поїздок у список назв транспортних засобів.
     *
     * @param trips колекція поїздок
     * @return незмінний список назв авто у початковому порядку поїздок
     */
    public static List<String> vehicleNames(List<Trip> trips) {
        return streamOf(trips)
                .map(Trip::getVehicle)
                .toList();
    }

    /**
     * Запит 3 ({@code groupingBy}): обчислює фактичну витрату пального на 100 км за кожним авто.
     * Використовує {@link Collectors#teeing} для сумування витраченого пального та пробігу по групі:
     * {@code (sumFuel / sumKm) * 100.0}.
     *
     * @param trips колекція поїздок
     * @return карта {@code авто -> витрата пального (л/100 км)} зі збереженням порядку першої появи авто
     */
    public static Map<String, Double> fuelPer100KmByVehicle(List<Trip> trips) {
        return streamOf(trips)
                .collect(Collectors.groupingBy(
                        Trip::getVehicle,
                        LinkedHashMap::new,
                        Collectors.teeing(
                                Collectors.summingDouble(Trip::getFuelLiters),
                                Collectors.summingDouble(Trip::getKm),
                                (totalFuel, totalKm) -> totalKm > 0.0 ? (totalFuel / totalKm) * 100.0 : 0.0)));
    }

    /**
     * Запит 4 ({@code summarizingDouble}): повертає зведену статистику кілометражу поїздок
     * (кількість, сума, мінімум, максимум, середнє).
     *
     * @param trips колекція поїздок
     * @return {@link DoubleSummaryStatistics} за полем {@link Trip#getKm()}
     */
    public static DoubleSummaryStatistics kmStatistics(List<Trip> trips) {
        return streamOf(trips)
                .collect(Collectors.summarizingDouble(Trip::getKm));
    }

    /**
     * Запит 5 ({@code sorted + limit}): повертає перші {@code limit} поїздок,
     * впорядкованих за кілометражем за спаданням, а за однакового кілометражу — за датою за зростанням.
     *
     * @param trips колекція поїздок
     * @param limit максимальна кількість записів у результаті (&gt;= 0)
     * @return незмінний список перших {@code limit} відсортованих поїздок
     * @throws IllegalArgumentException якщо {@code limit < 0}
     */
    public static List<Trip> topTripsByKm(List<Trip> trips, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Ліміт top-N не може бути від'ємним");
        }
        Comparator<Trip> byKmDescThenDateAsc = Comparator
                .comparingDouble(Trip::getKm)
                .reversed()
                .thenComparing(trip -> LocalDate.parse(trip.getDate()));

        return streamOf(trips)
                .sorted(byKmDescThenDateAsc)
                .limit(limit)
                .toList();
    }

    /**
     * Пошук ({@code Optional}): знаходить першу поїздку за назвою авто та датою.
     *
     * @param trips колекція поїздок
     * @param vehicle назва транспортного засобу
     * @param date дата поїздки у форматі ISO ({@code yyyy-MM-dd})
     * @return {@link Optional} із першим знайденим записом або {@link Optional#empty()}
     */
    public static Optional<Trip> findByVehicleAndDate(List<Trip> trips, String vehicle, String date) {
        Objects.requireNonNull(vehicle, "Назва авто не може бути null");
        Objects.requireNonNull(date, "Дата поїздки не може бути null");
        return streamOf(trips)
                .filter(trip -> trip.getVehicle().equals(vehicle) && trip.getDate().equals(date))
                .findFirst();
    }

    /**
     * Завдання із зірочкою: дворівневе групування {@code groupingBy} усередині {@code groupingBy}.
     * Групує поїздки спочатку за типом перевезень ({@link TripKind}), потім за авто,
     * та обчислює сумарний кілометраж для кожного авто в межах категорії.
     *
     * @param trips колекція поїздок
     * @return вкладена карта {@code TripKind -> (авто -> сумарний кілометраж)}
     */
    public static Map<TripKind, Map<String, Double>> totalKmByKindAndVehicle(List<Trip> trips) {
        return streamOf(trips)
                .collect(Collectors.groupingBy(
                        Trip::getKind,
                        () -> new EnumMap<>(TripKind.class),
                        Collectors.groupingBy(
                                Trip::getVehicle,
                                LinkedHashMap::new,
                                Collectors.summingDouble(Trip::getKm))));
    }

    private static Stream<Trip> streamOf(List<Trip> trips) {
        return Objects.requireNonNull(trips, "Список поїздок не може бути null").stream();
    }
}