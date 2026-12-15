package ua.khpi.oop1.lab16;

/**
 * Предметна логіка перетворення одиниць довжини між метрами та сантиметрами.
 *
 * <p>Підтримуються два напрями: {@value #M_TO_CM} (метри в сантиметри)
 * та {@value #CM_TO_M} (сантиметри в метри).
 */
public final class UnitConverter {

    /** Напрям перетворення метрів у сантиметри. */
    public static final String M_TO_CM = "m2cm";

    /** Напрям перетворення сантиметрів у метри. */
    public static final String CM_TO_M = "cm2m";

    /** Позначення сантиметрів у вихідному результаті. */
    public static final String UNIT_CM = "см";

    /** Позначення метрів у вихідному результаті. */
    public static final String UNIT_M = "м";

    private static final double CM_PER_METER = 100.0;

    private UnitConverter() { }

    /**
     * Перевіряє, чи підтримується вказаний напрям перетворення.
     *
     * @param direction назва напряму ({@value #M_TO_CM} або {@value #CM_TO_M})
     * @return {@code true}, якщо напрям підтримується; інакше {@code false}
     */
    public static boolean isSupportedDirection(String direction) {
        return M_TO_CM.equals(direction) || CM_TO_M.equals(direction);
    }

    /**
     * Виконує перетворення невід'ємної довжини у вказаному напрямі.
     *
     * @param direction напрям перетворення: {@value #M_TO_CM} або {@value #CM_TO_M}
     * @param value вхідне невід'ємне скінченне значення
     * @return результат перетворення у вигляді {@link ConversionResult}
     * @throws IllegalArgumentException якщо напрям невідомий, значення не є скінченним,
     *         від'ємне або результат виходить за межі {@code double}
     */
    public static ConversionResult convert(String direction, double value) {
        if (!isSupportedDirection(direction)) {
            throw new IllegalArgumentException("невідома одиниця або напрям: " + direction);
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("значення має бути скінченним числом");
        }
        if (value < 0.0) {
            throw new IllegalArgumentException("значення має бути невід'ємним");
        }
        double normalized = value == 0.0 ? 0.0 : value;
        if (M_TO_CM.equals(direction)) {
            double result = normalized * CM_PER_METER;
            if (!Double.isFinite(result)) {
                throw new IllegalArgumentException("результат виходить за межі допустимого діапазону");
            }
            return new ConversionResult(result, UNIT_CM);
        }
        return new ConversionResult(normalized / CM_PER_METER, UNIT_M);
    }
}