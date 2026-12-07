package ua.khpi.oop1.lab14.ui;

import java.util.Scanner;
import ua.khpi.oop1.lab14.model.Temperature;
import ua.khpi.oop1.lab14.service.TemperatureService;

/**
 * Консольний адаптер: перетворює один рядок команди на виклик предметноїоперації та повертає текст відповіді.
 * Підтримувані команди: {@code convert <звідки> <куди> <значення>} і
 * {@code help}. Адаптер сам нічого не друкує: відповідь виводить точка входу.
 * Форму команди, кількість аргументів, назви шкал і формат числа перевіряє
 * адаптер до виклику сервісу; допустимість значення перевіряє предметна частина.
 */
public final class ConsoleAdapter {
    private static final String USAGE = "використання: convert <звідки C або F> <куди C або F> <значення>";
    private static final String HELP = "convert C F <значення> -> °F\nconvert F C <значення> -> °C";

    private final TemperatureFormatter formatter = new TemperatureFormatter();

    /**
     * Виконує одну команду.
     * <p>Порожній рядок і {@code help} дають довідку, будь-яка помилка вводу — відповідне повідомлення.
     * @param line рядок команди без символа переведення рядка
     * @return текст відповіді, який потрібно показати користувачу
     */
    public String execute(String line) {
        try (Scanner tokens = new Scanner(line)) {
            if (!tokens.hasNext()) {
                return HELP;
            }
            String name = tokens.next();
            if (name.equals("help")) {
                return tokens.hasNext() ? USAGE : HELP;
            }
            if (!name.equals("convert") || !tokens.hasNext()) {
                return USAGE;
            }
            String from = tokens.next();
            if (!tokens.hasNext()) {
                return USAGE;
            }
            String to = tokens.next();
            if (!tokens.hasNext()) {
                return USAGE;
            }
            String valueText = tokens.next();
            if (tokens.hasNext()) {
                return USAGE;
            }
            if (!Temperature.isScale(from) || !Temperature.isScale(to)) {
                return USAGE;
            }
            try {
                double value = Double.parseDouble(valueText);
                Temperature result = TemperatureService.convert(from, to, value);
                return formatter.format(result);
            } catch (NumberFormatException exception) {
                return "некоректне число";
            } catch (IllegalArgumentException exception) {
                return exception.getMessage();
            }
        }
    }
}