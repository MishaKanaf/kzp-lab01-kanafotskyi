package ua.lpnu.kzp;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Універсальний рефлексивний експортер анотованих полів у формат UTF-8 CSV.
 *
 * @param <T> тип записів
 */
public final class CsvExporter<T> implements Exporter<T> {

    private final boolean useCache;

    /**
     * Створює експортер із увімкненим кешуванням рефлексивних полів.
     */
    public CsvExporter() {
        this(true);
    }

    /**
     * Створює експортер із можливістю керування кешем полів.
     *
     * @param useCache {@code true} для використання {@link ExportFieldCache}
     */
    public CsvExporter(boolean useCache) {
        this.useCache = useCache;
    }

    @Override
    public void export(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        write(path, type, records, useCache);
    }

    /**
     * Записує анотовані поля записів у UTF-8 CSV із використанням кешу.
     *
     * @param <T>     тип записів
     * @param path    шлях до файла
     * @param type    клас записів
     * @param records записи для експорту
     * @throws DataStorageException якщо експорт неможливий
     */
    public static <T> void write(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        write(path, type, records, true);
    }

    /**
     * Записує анотовані поля записів у UTF-8 CSV.
     *
     * @param <T>      тип записів
     * @param path     шлях до файла
     * @param type     клас записів
     * @param records  записи для експорту
     * @param useCache чи використовувати кеш рефлексії
     * @throws DataStorageException якщо експорт неможливий
     */
    public static <T> void write(Path path, Class<T> type, List<? extends T> records, boolean useCache)
            throws DataStorageException {
        Objects.requireNonNull(path, "Шлях до файла не може бути null");
        Objects.requireNonNull(type, "Тип класу не може бути null");
        Objects.requireNonNull(records, "Список записів не може бути null");

        List<Field> fields = useCache
                ? ExportFieldCache.getAnnotatedFields(type)
                : ExportFieldCache.resolveAnnotatedFields(type);

        String header = fields.stream()
                .map(field -> escape(field.getAnnotation(CsvColumn.class).value()))
                .collect(Collectors.joining(","));

        StringBuilder csv = new StringBuilder(header).append(System.lineSeparator());

        for (T record : records) {
            if (record == null) {
                throw new DataStorageException("Список записів містить null-елемент");
            }
            List<String> values = new ArrayList<>(fields.size());
            for (Field field : fields) {
                try {
                    values.add(escape(field.get(record)));
                } catch (IllegalAccessException exception) {
                    throw new DataStorageException(
                            "Не вдалося прочитати поле %s".formatted(field.getName()), exception);
                }
            }
            csv.append(String.join(",", values)).append(System.lineSeparator());
        }

        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, csv.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException exception) {
            throw new DataStorageException("Не вдалося записати CSV-файл: %s".formatted(path), exception);
        }
    }

    /**
     * Екранує значення за правилами CSV (кома, подвійна лапка, перенесення рядка).
     *
     * @param value значення поля
     * @return коректно екранований рядок
     */
    static String escape(Object value) {
        String text = Objects.toString(value, "");
        boolean quoted = text.contains(",")
                || text.contains("\"")
                || text.contains("\r")
                || text.contains("\n");
        return quoted
                ? "\"%s\"".formatted(text.replace("\"", "\"\""))
                : text;
    }
}