package ua.khpi.oop1.lab15;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Послідовний запис і читання двійкових записів фіксованої довжини (поглиблений рівень A).
 *
 * <p>Кожен запис займає 12 байтів у порядку big-endian без заголовків і роздільників:
 * 4 байти додатного {@code int} (номер каналу) та 8 байтів скінченного {@code double} (показ).
 */
public final class BinaryReadings {
    private static final int RECORD_BYTES = 12;

    private BinaryReadings() { }

    /**
     * Записує всі вимірювання з реєстру у двійковий файл у вихідному порядку.
     *
     * @param readings реєстр вимірювань для експорту
     * @param target шлях до цільового двійкового файлу
     * @throws IOException якщо виникла помилка створення, запису або закриття файлу
     */
    public static void export(ReadingStore readings, Path target) throws IOException {
        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(target))) {
            for (int i = 0; i < readings.size(); i++) {
                ReadingStore.Reading r = readings.get(i);
                out.writeInt(r.channel());
                out.writeDouble(r.value());
            }
        }
    }

    /**
     * Читає двійкові записи фіксованої довжини у новий реєстр із перевіркою кратності
     * довжини файлу 12 байтам, місткості та коректності кожного запису.
     *
     * @param source шлях до двійкового файлу
     * @param capacity максимальна місткість створюваного реєстру
     * @return реєстр із відновленими вимірюваннями у порядку файлу
     * @throws IOException якщо файл відсутній, його довжина не кратна 12,
     *         перевищено місткість, виник передчасний кінець файлу або запис некоректний
     */
    public static ReadingStore read(Path source, int capacity) throws IOException {
        if (!Files.isRegularFile(source)) {
            throw new IOException("file not found or not a regular file");
        }
        long bytes = Files.size(source);
        if (bytes % RECORD_BYTES != 0 || bytes / RECORD_BYTES > capacity) {
            throw new IOException("incomplete record or capacity exceeded");
        }
        ReadingStore result = new ReadingStore(capacity);
        try (DataInputStream in = new DataInputStream(Files.newInputStream(source))) {
            for (long i = 0; i < bytes / RECORD_BYTES; i++) {
                try {
                    result.add(new ReadingStore.Reading(in.readInt(), in.readDouble()));
                } catch (EOFException ex) {
                    throw new IOException("incomplete record " + i, ex);
                } catch (IllegalArgumentException ex) {
                    throw new IOException("invalid record " + i + ": " + ex.getMessage(), ex);
                }
            }
        }
        return result;
    }
}