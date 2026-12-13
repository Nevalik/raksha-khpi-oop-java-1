package ua.khpi.oop1.lab15;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import ua.khpi.oop1.lab15.model.Temperature;
import ua.khpi.oop1.lab15.service.TemperatureService;

/**
 * Впорядковане сховище історії операцій перетворення температури фіксованої місткості.
 *
 * <p>Текстовий формат файлу UTF-8 без заголовка і BOM: один запис на рядок у вигляді
 * {@code <from> <to> <value>}, де {@code value} серіалізується через {@link Double#toString(double)}.
 * Під час завантаження всі рядки перевіряються у тимчасовому масиві; поточний стан
 * замінюється лише після успішного читання й закриття файлу.
 */
public final class ConversionStore {

    /**
     * Окремий запис операції перетворення температури.
     *
     * @param from початкова шкала ({@code "C"} або {@code "F"})
     * @param to цільова шкала ({@code "C"} або {@code "F"})
     * @param value введене значення температури у шкалі {@code from}
     */
    public record Conversion(String from, String to, double value) {
        /**
         * Перевіряє коректність шкал, вхідного значення та допустимість результату перетворення.
         *
         * @throws IllegalArgumentException якщо шкала невідома, значення нескінченне,
         *         нижче абсолютного нуля або результат виходить за межі діапазону
         */
        public Conversion {
            TemperatureService.convert(from, to, value);
        }

        /**
         * Обчислює результат перетворення для збережених параметрів операції.
         *
         * @return температура у цільовій шкалі {@code to}
         */
        public Temperature result() {
            return TemperatureService.convert(from, to, value);
        }
    }

    private final Conversion[] entries;
    private int size;

    /**
     * Створює порожнє сховище заданої місткості.
     *
     * @param capacity максимальна кількість записів у сховищі
     * @throws IllegalArgumentException якщо {@code capacity < 0}
     */
    public ConversionStore(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("negative capacity");
        }
        entries = new Conversion[capacity];
    }

    /**
     * Повертає поточну кількість збережених операцій.
     *
     * @return логічний розмір сховища
     */
    public int size() {
        return size;
    }

    /**
     * Повертає запис операції за індексом.
     *
     * @param index індекс запису в межах {@code [0, size())}
     * @return запис операції на вказаній позиції
     * @throws IndexOutOfBoundsException якщо індекс виходить за межі логічного розміру
     */
    public Conversion get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(index);
        }
        return entries[index];
    }

    /**
     * Додає запис операції у кінець сховища.
     *
     * @param entry запис операції для додавання
     * @throws IllegalArgumentException якщо {@code entry == null} або перевищено місткість сховища
     */
    public void add(Conversion entry) {
        if (entry == null) {
            throw new IllegalArgumentException("missing conversion");
        }
        if (size == entries.length) {
            throw new IllegalArgumentException("capacity exceeded");
        }
        entries[size++] = entry;
    }

    /**
     * Зберігає всі наявні записи у текстовий файл UTF-8.
     * Для порожнього сховища створюється порожній файл нульової довжини.
     *
     * @param path шлях до вихідного файлу
     * @throws IOException якщо виникла помилка відкриття, запису або закриття файлу
     */
    public void save(Path path) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (int i = 0; i < size; i++) {
                Conversion c = entries[i];
                out.write(c.from() + " " + c.to() + " " + Double.toString(c.value()));
                out.write('\n');
            }
        }
    }

    /**
     * Повністю читає та перевіряє записи з текстового файлу UTF-8 і замінює поточний стан сховища.
     * Якщо виникає помилка вводу-виводу або порушення формату будь-якого рядка,
     * попередні записи у сховищі залишаються без змін.
     *
     * @param path шлях до вхідного файлу
     * @throws IOException якщо файл недоступний, містить некоректний UTF-8 або рядок із порушенням формату
     */
    public void load(Path path) throws IOException {
        Conversion[] candidate = new Conversion[entries.length];
        int count = 0;
        try (BufferedReader in = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                try {
                    if (count == candidate.length) {
                        throw new IllegalArgumentException("capacity exceeded");
                    }
                    int firstSpace = line.indexOf(' ');
                    int secondSpace = firstSpace < 0 ? -1 : line.indexOf(' ', firstSpace + 1);
                    if (firstSpace <= 0
                            || secondSpace <= firstSpace + 1
                            || secondSpace != line.lastIndexOf(' ')
                            || secondSpace == line.length() - 1) {
                        throw new IllegalArgumentException("expected <from> <to> <value>");
                    }
                    String from = line.substring(0, firstSpace);
                    String to = line.substring(firstSpace + 1, secondSpace);
                    String valueText = line.substring(secondSpace + 1);
                    if (!Temperature.isScale(from) || !Temperature.isScale(to)) {
                        throw new IllegalArgumentException("invalid scale");
                    }
                    if (hasWhitespace(valueText)) {
                        throw new IllegalArgumentException("invalid whitespace");
                    }
                    double value = Double.parseDouble(valueText);
                    candidate[count++] = new Conversion(from, to, value);
                } catch (IllegalArgumentException ex) {
                    throw new IOException("line " + lineNumber + ": " + ex.getMessage(), ex);
                }
            }
        }
        System.arraycopy(candidate, 0, entries, 0, count);
        Arrays.fill(entries, count, entries.length, null);
        size = count;
    }

    private static boolean hasWhitespace(String text) {
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch <= ' ' || Character.isWhitespace(ch)) {
                return true;
            }
        }
        return false;
    }
}