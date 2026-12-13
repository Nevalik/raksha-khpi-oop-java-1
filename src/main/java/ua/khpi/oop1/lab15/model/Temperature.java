package ua.khpi.oop1.lab15.model;

/**
 * Предметний об'єкт: незмінна температура у шкалі Цельсія або Фаренгейта.
 *
 * <p>Клас гарантує коректний стан: шкала відома, значення скінченне і не нижче абсолютного нуля.
 */
public final class Temperature {
    /** Позначення шкали Цельсія. */
    public static final String CELSIUS = "C";

    /** Позначення шкали Фаренгейта. */
    public static final String FAHRENHEIT = "F";

    private static final double ABSOLUTE_ZERO_C = -273.15;
    private static final double ABSOLUTE_ZERO_F = -459.67;

    private static final double SAFE_FACTOR_LIMIT = Double.MAX_VALUE / 9.0;

    private final double value;
    private final String scale;

    /**
     * Створює температуру з перевіркою допустимості значення.
     *
     * @param value числове значення температури
     * @param scale шкала: {@code "C"} або {@code "F"}
     * @throws IllegalArgumentException якщо шкала невідома, значення нескінченне чи {@code NaN}
     *         або значення нижче абсолютного нуля
     */
    public Temperature(double value, String scale) {
        if (!isScale(scale)) {
            throw new IllegalArgumentException("невідома шкала");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("значення має бути скінченним");
        }
        double limit = CELSIUS.equals(scale) ? ABSOLUTE_ZERO_C : ABSOLUTE_ZERO_F;
        if (value < limit) {
            throw new IllegalArgumentException("значення нижче абсолютного нуля");
        }
        this.value = value;
        this.scale = scale;
    }

    /**
     * Перевіряє, чи є текст назвою підтримуваної шкали.
     *
     * @param scale текст для перевірки
     * @return {@code true} для {@code "C"} і {@code "F"}, інакше {@code false}
     */
    public static boolean isScale(String scale) {
        return CELSIUS.equals(scale) || FAHRENHEIT.equals(scale);
    }

    /**
     * Повертає числове значення температури.
     *
     * @return значення у власній шкалі об'єкта
     */
    public double value() {
        return value;
    }

    /**
     * Повертає шкалу температури.
     *
     * @return {@code "C"} або {@code "F"}
     */
    public String scale() {
        return scale;
    }

    /**
     * Переводить температуру в іншу шкалу.
     *
     * <p>Перетворення {@code C} у {@code F}: {@code v * 9 / 5 + 32};
     * {@code F} у {@code C}: {@code (v - 32) * 5 / 9}.
     * Якщо цільова шкала збігається з поточною, повертається цей самий об'єкт.
     *
     * @param target цільова шкала: {@code "C"} або {@code "F"}
     * @return температура в цільовій шкалі
     * @throws IllegalArgumentException якщо цільова шкала невідома або результат не є скінченним числом
     */
    public Temperature to(String target) {
        if (!isScale(target)) {
            throw new IllegalArgumentException("невідома шкала");
        }
        if (target.equals(scale)) {
            return this;
        }
        if (scale.equals(CELSIUS)) {
            return new Temperature(requireFinite(celsiusToFahrenheit(value)), FAHRENHEIT);
        }
        return new Temperature(requireFinite(fahrenheitToCelsius(value)), CELSIUS);
    }

    private static double celsiusToFahrenheit(double celsius) {
        if (Math.abs(celsius) <= SAFE_FACTOR_LIMIT) {
            return celsius * 9.0 / 5.0 + 32.0;
        }
        return celsius / 5.0 * 9.0 + 32.0;
    }

    private static double fahrenheitToCelsius(double fahrenheit) {
        double shifted = fahrenheit - 32.0;
        if (Math.abs(shifted) <= SAFE_FACTOR_LIMIT) {
            return shifted * 5.0 / 9.0;
        }
        return shifted / 9.0 * 5.0;
    }

    private static double requireFinite(double result) {
        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("результат виходить за межі допустимого діапазону");
        }
        return result;
    }
}