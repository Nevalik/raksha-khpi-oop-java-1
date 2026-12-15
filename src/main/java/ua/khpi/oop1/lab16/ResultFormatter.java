package ua.khpi.oop1.lab16;

/**
 * Форматування результату {@link ConversionResult} для консольного виведення.
 */
public final class ResultFormatter {

    private static final double INTEGER_LIMIT = 1e15;

    private ResultFormatter() { }

    /**
     * Перетворює результат на рядок виду {@code 250 см} або {@code 2.5 м}.
     * Цілі значення в межах точності {@code long} друкуються без дробової частини.
     *
     * @param result готовий результат перетворення
     * @return відформатований текст зі значенням та одиницею вимірювання
     * @throws IllegalArgumentException якщо {@code result} дорівнює {@code null}
     */
    public static String format(ConversionResult result) {
        if (result == null) {
            throw new IllegalArgumentException("результат не може бути null");
        }
        return formatNumber(result.value()) + " " + result.unit();
    }

    private static String formatNumber(double value) {
        if (Math.abs(value) < INTEGER_LIMIT && value == Math.rint(value)) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }
}