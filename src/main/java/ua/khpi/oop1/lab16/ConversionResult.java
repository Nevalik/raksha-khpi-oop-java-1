package ua.khpi.oop1.lab16;

/**
 * Незмінний результат перетворення одиниці довжини.
 *
 * @param value обчислене невід'ємне скінченне значення
 * @param unit позначення цільової одиниці вимірювання ({@code "см"} або {@code "м"})
 */
public record ConversionResult(double value, String unit) {

    /**
     * Перевіряє інваріанти результату перетворення.
     *
     * @throws IllegalArgumentException якщо значення не є скінченним, від'ємне
     *         або позначення одиниці порожнє
     */
    public ConversionResult {
        if (!Double.isFinite(value) || value < 0.0) {
            throw new IllegalArgumentException("результат має бути невід'ємним скінченним числом");
        }
        if (unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("одиниця вимірювання не може бути порожньою");
        }
        value = value == 0.0 ? 0.0 : value;
    }
}