package ua.lpnu.kzp;

import java.nio.file.Path;
import java.util.List;

/**
 * Спільний контракт експортера анотованих записів у файл.
 *
 * @param <T> тип експортованих записів
 */
public interface Exporter<T> {

    /**
     * Записує список записів у файл за вказаним шляхом.
     *
     * @param path    шлях до цільового файла
     * @param type    клас записів з анотаціями {@link CsvColumn}
     * @param records колекція записів для експорту
     * @throws DataStorageException якщо сталася помилка рефлексії або запису
     */
    void export(Path path, Class<T> type, List<? extends T> records) throws DataStorageException;
}