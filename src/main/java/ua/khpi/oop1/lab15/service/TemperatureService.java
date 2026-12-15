package ua.khpi.oop1.lab15.service;

import ua.khpi.oop1.lab15.model.Temperature;

/**
 * Предметна операція перетворення температури.
 */
public final class TemperatureService {
    private TemperatureService() { }

    /**
     * Перетворює значення зі шкали {@code from} у шкалу {@code to}.
     *
     * @param from шкала вхідного значення: {@code "C"} або {@code "F"}
     * @param to шкала результату: {@code "C"} або {@code "F"}
     * @param value вхідне значення температури
     * @return температура в шкалі {@code to}
     * @throws IllegalArgumentException якщо шкала невідома, значення нескінченне чи {@code NaN},
     *         значення нижче абсолютного нуля або результат виходить за межі {@code double}
     */
    public static Temperature convert(String from, String to, double value) {
        return new Temperature(value, from).to(to);
    }
}