package ua.lpnu.kzp;

/**
 * Допоміжний незмінний запис пробігу та витрати пального для однієї поїздки.
 *
 * @param km пробіг у кілометрах (має бути &gt; 0 та скінченним)
 * @param fuelLiters витрата пального у літрах (має бути &gt;= 0 та скінченною)
 */
public record MileageFuel(double km, double fuelLiters) {

    /**
     * Компактний конструктор із перевіркою допустимих значень.
     */
    public MileageFuel {
        if (!Double.isFinite(km) || km <= 0.0) {
            throw new IllegalArgumentException("Пробіг має бути скінченним і більшим за 0");
        }
        if (!Double.isFinite(fuelLiters) || fuelLiters < 0.0) {
            throw new IllegalArgumentException("Витрата пального має бути скінченною і не від'ємною");
        }
    }
}