package ua.lpnu.kzp;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Кешує та надає детермінований список полів із {@link CsvColumn}, включно з успадкованими.
 */
public final class ExportFieldCache {

    private static final Map<Class<?>, List<Field>> CACHE = new ConcurrentHashMap<>();

    private ExportFieldCache() {
    }

    public static List<Field> getAnnotatedFields(Class<?> type) throws DataStorageException {
        Objects.requireNonNull(type, "Тип не може бути null");
        List<Field> cached = CACHE.get(type);
        if (cached != null) {
            return cached;
        }
        List<Field> resolved = resolveAnnotatedFields(type);
        List<Field> existing = CACHE.putIfAbsent(type, resolved);
        return existing != null ? existing : resolved;
    }

    public static List<Field> resolveAnnotatedFields(Class<?> type) throws DataStorageException {
        Objects.requireNonNull(type, "Тип не може бути null");
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            fields.addAll(Arrays.stream(current.getDeclaredFields())
                    .filter(field -> field.isAnnotationPresent(CsvColumn.class))
                    .toList());
        }
        if (fields.isEmpty()) {
            throw new DataStorageException("Клас %s не має полів із анотацією @CsvColumn".formatted(type.getName()));
        }
        fields.sort(Comparator.comparing(Field::getName)
                .thenComparing(f -> f.getDeclaringClass().getName()));
        for (Field field : fields) {
            if (!field.trySetAccessible()) {
                throw new DataStorageException("Немає доступу до поля %s".formatted(field.getName()));
            }
        }
        return List.copyOf(fields);
    }

    public static void clear() {
        CACHE.clear();
    }
}