package ua.khpi.oop1.lab16;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Точка входу виконуваного JAR-файлу консольного перетворювача одиниць довжини.
 *
 * <p>Синтаксис запуску:
 * <ul>
 *   <li>{@code java -jar lab16-1.0-SNAPSHOT.jar <m2cm|cm2m> <значення>} — виконати перетворення;</li>
 *   <li>{@code java -jar lab16-1.0-SNAPSHOT.jar --help} — показати коротку довідку.</li>
 * </ul>
 */
public final class Main {

    /** Коротка довідка щодо синтаксису аргументів командного рядка. */
    public static final String USAGE =
            "Використання: java -jar lab16-1.0-SNAPSHOT.jar <m2cm|cm2m> <невід'ємне_число>";

    private Main() { }

    /**
     * Запускає застосунок і передає операційній системі код завершення.
     *
     * @param args аргументи командного рядка: напрям ({@code m2cm} або {@code cm2m})
     *             і невід'ємне число, або {@code --help}
     */
    public static void main(String[] args) {
        int status = run(args);
        if (status != 0) {
            System.exit(status);
        }
    }

    /**
     * Виконує розбір аргументів і перетворення без завершення поточного процесу JVM.
     *
     * @param args аргументи командного рядка
     * @return {@code 0} при успішному виконанні або {@code --help},
     *         {@code 2} при некоректних аргументах чи значенні
     */
    public static int run(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        return run(args, out, err);
    }

    /**
     * Виконує програму з явно переданими потоками виведення й помилок.
     *
     * @param args аргументи командного рядка
     * @param out потік стандартного виведення
     * @param err потік діагностичних повідомлень
     * @return {@code 0} при успіху, {@code 2} при помилці вхідних даних
     */
    public static int run(String[] args, PrintStream out, PrintStream err) {
        if (args == null || args.length == 0) {
            err.println("Помилка: не передано аргументи.");
            err.println(USAGE);
            return 2;
        }
        if (args.length == 1 && "--help".equals(args[0])) {
            out.println(USAGE);
            out.println("Напрями: m2cm (метри -> сантиметри), cm2m (сантиметри -> метри).");
            out.println("Приклад: java -jar lab16-1.0-SNAPSHOT.jar m2cm 2.5");
            return 0;
        }
        if (args.length != 2) {
            err.println("Помилка: очікується рівно два аргументи.");
            err.println(USAGE);
            return 2;
        }

        String direction = args[0];
        if (!UnitConverter.isSupportedDirection(direction)) {
            err.println("Помилка: невідома одиниця або напрям '" + direction + "'.");
            err.println(USAGE);
            return 2;
        }

        double value;
        try {
            value = Double.parseDouble(args[1]);
        } catch (NumberFormatException ex) {
            err.println("Помилка: некоректне число '" + args[1] + "'.");
            err.println(USAGE);
            return 2;
        }

        try {
            ConversionResult result = UnitConverter.convert(direction, value);
            out.println(ResultFormatter.format(result));
            return 0;
        } catch (IllegalArgumentException ex) {
            err.println("Помилка: " + ex.getMessage() + ".");
            err.println(USAGE);
            return 2;
        }
    }
}