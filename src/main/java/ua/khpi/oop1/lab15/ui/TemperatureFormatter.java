package ua.khpi.oop1.lab15.ui;

import java.util.Locale;
import ua.khpi.oop1.lab15.model.Temperature;

/**
 * Подання результату: перетворює готову температуру на текст із одиницею вимірювання.
 * Клас не розбирає команди й не виконує обчислень.
 */
public final class TemperatureFormatter {

    /**
     * Створює форматувальник температури.
     */
    public TemperatureFormatter() { }

    /**
     * Формує текст відповіді, наприклад {@code 32 °F}.
     * Ціле значення друкується без дробової частини, інше — із двома
     * десятковими знаками незалежно від локалі.
     *
     * @param temperature готовий результат перетворення
     * @return текст зі значенням і позначенням шкали
     */
    public String format(Temperature temperature) {
        return number(temperature.value()) + " °" + temperature.scale();
    }

    private String number(double value) {
        if (Math.abs(value) < 1e15 && value == Math.rint(value)) {
            return Long.toString((long) value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }
}