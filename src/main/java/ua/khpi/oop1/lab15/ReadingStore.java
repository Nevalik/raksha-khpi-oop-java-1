package ua.khpi.oop1.lab15;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Впорядкований реєстр температурних вимірювань фіксованої місткості.
 *
 * <p>Використовується для читання та збереження пар виду {@code T<номер> <значення>}
 * із унікальними додатними номерами каналів, зокрема під час експорту та читання
 * двійкових записів поглибленого рівня.
 */
public final class ReadingStore {

    /**
     * Окремий запис вимірювання каналу.
     *
     * @param channel додатний номер каналу
     * @param value скінченний показ температури
     */
    public record Reading(int channel, double value) {
        /**
         * Перевіряє, що номер каналу додатний, а показ температури скінченний.
         *
         * @throws IllegalArgumentException якщо {@code channel <= 0} або {@code value} не є скінченним
         */
        public Reading {
            if (channel <= 0 || !Double.isFinite(value)) {
                throw new IllegalArgumentException("invalid channel or value");
            }
        }
    }

    private final Reading[] readings;
    private int size;

    /**
     * Створює порожній реєстр вимірювань заданої місткості.
     *
     * @param capacity максимальна кількість записів
     * @throws IllegalArgumentException якщо {@code capacity < 0}
     */
    public ReadingStore(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("negative capacity");
        }
        readings = new Reading[capacity];
    }

    /**
     * Повертає кількість записів у реєстрі.
     *
     * @return поточний логічний розмір реєстру
     */
    public int size() {
        return size;
    }

    /**
     * Повертає запис вимірювання за індексом.
     *
     * @param index індекс у межах {@code [0, size())}
     * @return запис на вказаній позиції
     * @throws IndexOutOfBoundsException якщо індекс виходить за межі логічного розміру
     */
    public Reading get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(index);
        }
        return readings[index];
    }

    /**
     * Додає новий запис до реєстру за умови унікальності каналу.
     *
     * @param reading запис для додавання
     * @throws IllegalArgumentException якщо {@code reading == null}, перевищено місткість
     *         або канал із таким номером уже наявний
     */
    public void add(Reading reading) {
        if (reading == null) {
            throw new IllegalArgumentException("missing reading");
        }
        if (size == readings.length) {
            throw new IllegalArgumentException("capacity exceeded");
        }
        for (int i = 0; i < size; i++) {
            if (readings[i].channel() == reading.channel()) {
                throw new IllegalArgumentException("duplicate channel");
            }
        }
        readings[size++] = reading;
    }

    /**
     * Зберігає поточний реєстр у текстовий файл UTF-8 у форматі {@code T<channel> <value>}.
     *
     * @param path шлях до вихідного файлу
     * @throws IOException якщо виникла помилка відкриття, запису або закриття файлу
     */
    public void save(Path path) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (int i = 0; i < size; i++) {
                Reading r = readings[i];
                out.write("T" + r.channel() + " " + Double.toString(r.value()));
                out.write('\n');
            }
        }
    }

    /**
     * Читає й повністю перевіряє записи з текстового файлу UTF-8 перед заміною стану реєстру.
     * У разі будь-якої помилки попередні записи реєстру зберігаються незмінними.
     *
     * @param path шлях до вхідного файлу
     * @throws IOException якщо файл недоступний, пошкоджений або містить рядок із порушенням формату
     */
    public void load(Path path) throws IOException {
        Reading[] candidate = new Reading[readings.length];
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
                    int space = line.indexOf(' ');
                    if (space < 2 || space != line.lastIndexOf(' ') || space == line.length() - 1) {
                        throw new IllegalArgumentException("expected T<number> and one value");
                    }
                    String channelText = line.substring(0, space);
                    if (!channelText.matches("T[1-9][0-9]*")) {
                        throw new IllegalArgumentException("invalid channel");
                    }
                    int channel = Integer.parseInt(channelText.substring(1));
                    String valueText = line.substring(space + 1);
                    if (hasWhitespace(valueText)) {
                        throw new IllegalArgumentException("invalid whitespace");
                    }
                    double value = Double.parseDouble(valueText);
                    Reading reading = new Reading(channel, value);
                    for (int i = 0; i < count; i++) {
                        if (candidate[i].channel() == channel) {
                            throw new IllegalArgumentException("duplicate channel");
                        }
                    }
                    candidate[count++] = reading;
                } catch (IllegalArgumentException ex) {
                    throw new IOException("line " + lineNumber + ": " + ex.getMessage(), ex);
                }
            }
        }
        System.arraycopy(candidate, 0, readings, 0, count);
        Arrays.fill(readings, count, readings.length, null);
        size = count;
    }

    private static boolean hasWhitespace(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}