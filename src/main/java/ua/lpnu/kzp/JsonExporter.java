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

/**
 * Експортує анотовані поля класу у формат JSON (UTF-8), використовуючи спільні метадані {@link CsvColumn}.
 *
 * @param <T> тип записів
 */
public final class JsonExporter<T> implements Exporter<T> {

    @Override
    public void export(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        write(path, type, records);
    }

    /**
     * Записує колекцію записів у UTF-8 JSON-масив.
     *
     * @param <T>     тип записів
     * @param path    шлях до вихідного JSON-файла
     * @param type    клас записів
     * @param records записи для експорту
     * @throws DataStorageException якщо сталася помилка рефлексії або запису
     */
    public static <T> void write(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        Objects.requireNonNull(path, "Шлях до файла не може бути null");
        Objects.requireNonNull(type, "Тип класу не може бути null");
        Objects.requireNonNull(records, "Список записів не може бути null");

        List<Field> fields = ExportFieldCache.getAnnotatedFields(type);
        String sep = System.lineSeparator();
        StringBuilder json = new StringBuilder("[").append(sep);

        for (int r = 0; r < records.size(); r++) {
            T record = records.get(r);
            if (record == null) {
                throw new DataStorageException("Список записів містить null-елемент");
            }
            json.append("  {").append(sep);
            List<String> props = new ArrayList<>(fields.size());
            for (Field field : fields) {
                String colName = field.getAnnotation(CsvColumn.class).value();
                try {
                    Object val = field.get(record);
                    props.add("    \"%s\": %s".formatted(escapeJson(colName), formatJsonValue(val)));
                } catch (IllegalAccessException exception) {
                    throw new DataStorageException(
                            "Не вдалося прочитати поле %s".formatted(field.getName()), exception);
                }
            }
            json.append(String.join("," + sep, props)).append(sep);
            json.append("  }");
            if (r + 1 < records.size()) {
                json.append(",");
            }
            json.append(sep);
        }
        json.append("]").append(sep);

        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, json.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException exception) {
            throw new DataStorageException("Не вдалося записати JSON-файл: %s".formatted(path), exception);
        }
    }

    private static String formatJsonValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        return "\"%s\"".formatted(escapeJson(value.toString()));
    }

    private static String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}