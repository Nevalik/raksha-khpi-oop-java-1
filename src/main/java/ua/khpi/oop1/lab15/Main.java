package ua.khpi.oop1.lab15;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import ua.khpi.oop1.lab15.ui.TemperatureFormatter;

/**
 * Точка входу консольної програми конвертера температури з текстовим збереженням UTF-8
 * та двійковими командами поглибленого рівня A.
 *
 * <p>Режими запуску:
 * <ul>
 *   <li>{@code Main [file]} — інтерактивний режим із командами {@code convert}, {@code list},
 *       {@code save}, {@code load}, {@code help}, {@code exit}; за відсутності аргументу
 *       використовується {@code conversions.txt};</li>
 *   <li>{@code Main --export-bin <text> <binary>} — перевірка текстового файлу вимірювань
 *       та експорт у 12-байтний двійковий формат;</li>
 *   <li>{@code Main --show-bin <binary>} — читання та виведення записів із двійкового файлу.</li>
 * </ul>
 */
public final class Main {
    private static final int DEFAULT_CAPACITY = 100;
    private static final String HELP =
            "convert <C|F> <C|F> <value> | list | save | load | help | exit";

    private Main() { }

    /**
     * Запускає програму в інтерактивному режимі або виконує одноразову двійкову команду.
     *
     * @param args аргументи командного рядка: необов'язковий шлях до файлу історії
     *             або параметри {@code --export-bin} / {@code --show-bin}
     */
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        try {
            if (args.length > 0 && (args[0].equals("--export-bin")
                    || args[0].equals("--show-bin"))) {
                binaryCommand(args, out);
                return;
            }
            if (args.length > 1) {
                err.println("Usage: Main [file]");
                return;
            }
            Path path = Path.of(args.length == 0 ? "conversions.txt" : args[0]);
            ConversionStore store = new ConversionStore(DEFAULT_CAPACITY);
            TemperatureFormatter formatter = new TemperatureFormatter();

            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = in.readLine()) != null) {
                    String trimmed = line.replace("\uFEFF", "").trim();
                    if (trimmed.isEmpty()) {
                        out.println(HELP);
                        continue;
                    }
                    String[] words = trimmed.split("\\s+");
                    try {
                        switch (words[0]) {
                            case "convert" -> {
                                if (words.length != 4) {
                                    throw new IllegalArgumentException(
                                            "usage: convert <C|F> <C|F> <value>");
                                }
                                double value = Double.parseDouble(words[3]);
                                ConversionStore.Conversion entry =
                                        new ConversionStore.Conversion(words[1], words[2], value);
                                store.add(entry);
                                out.println(formatter.format(entry.result()));
                            }
                            case "list" -> {
                                requireCount(words, 1);
                                for (int i = 0; i < store.size(); i++) {
                                    ConversionStore.Conversion c = store.get(i);
                                    out.println(c.from() + " " + c.to() + " "
                                            + Double.toString(c.value())
                                            + " -> " + formatter.format(c.result()));
                                }
                                out.println("count: " + store.size());
                            }
                            case "save" -> {
                                requireCount(words, 1);
                                store.save(path);
                                out.println("saved: " + store.size());
                            }
                            case "load" -> {
                                requireCount(words, 1);
                                store.load(path);
                                out.println("loaded: " + store.size());
                            }
                            case "help" -> {
                                requireCount(words, 1);
                                out.println(HELP);
                            }
                            case "exit" -> {
                                requireCount(words, 1);
                                return;
                            }
                            default -> err.println("unknown command");
                        }
                    } catch (IOException ex) {
                        err.println("error: " + path + ": " + describeIoError(ex));
                    } catch (IllegalArgumentException ex) {
                        err.println("error: " + ex.getMessage());
                    }
                }
            }
        } catch (IOException ex) {
            err.println("error: " + describeIoError(ex));
            System.exit(1);
        } catch (IllegalArgumentException ex) {
            err.println("error: " + ex.getMessage());
            System.exit(1);
        }
    }

    private static void requireCount(String[] words, int count) {
        if (words.length != count) {
            throw new IllegalArgumentException("invalid number of arguments");
        }
    }

    private static String describeIoError(IOException ex) {
        String message = ex.getMessage();
        if (message == null || message.isEmpty()) {
            return ex.getClass().getSimpleName();
        }
        return ex.getClass() == IOException.class
                ? message
                : ex.getClass().getSimpleName() + ": " + message;
    }

    private static void binaryCommand(String[] args, PrintStream out) throws IOException {
        if (args.length == 3 && args[0].equals("--export-bin")) {
            Path source = Path.of(args[1]);
            Path target = Path.of(args[2]);
            if (source.toAbsolutePath().normalize().equals(target.toAbsolutePath().normalize())
                    || (Files.exists(source) && Files.exists(target)
                    && Files.isSameFile(source, target))) {
                throw new IOException("input and output must be different files");
            }
            ReadingStore store = new ReadingStore(DEFAULT_CAPACITY);
            store.load(source);
            BinaryReadings.export(store, target);
        } else if (args.length == 2 && args[0].equals("--show-bin")) {
            ReadingStore store = BinaryReadings.read(Path.of(args[1]), DEFAULT_CAPACITY);
            for (int i = 0; i < store.size(); i++) {
                ReadingStore.Reading r = store.get(i);
                out.println("T" + r.channel() + " " + r.value());
            }
        } else {
            throw new IllegalArgumentException("invalid binary command");
        }
    }
}