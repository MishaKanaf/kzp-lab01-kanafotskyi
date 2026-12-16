package ua.lpnu.kzp;

/**
 * Повідомляє про помилку зберігання, розбору CSV або рефлексивного доступу.
 */
public class DataStorageException extends Exception {

    /**
     * Створює виняток із пояснювальним повідомленням.
     *
     * @param message опис помилки
     */
    public DataStorageException(String message) {
        super(message);
    }

    /**
     * Створює виняток із повідомленням та першопричиною.
     *
     * @param message опис помилки
     * @param cause   початковий виняток
     */
    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}