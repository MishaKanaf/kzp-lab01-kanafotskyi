package ua.lpnu.kzp;

/**
 * Категорія поїздки автопарку (Варіант 7).
 */
public enum TripKind {

    /** Пасажирське перевезення. */
    PASSENGER("пасажирська"),

    /** Вантажне перевезення. */
    CARGO("вантажна");

    private final String label;

    TripKind(String label) {
        this.label = label;
    }

    /**
     * Повертає текстову назву категорії поїздки для звіту.
     *
     * @return текстовий підпис категорії
     */
    public String label() {
        return label;
    }
}