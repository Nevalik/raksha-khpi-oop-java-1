package ua.khpi.oop1.lab14.ui;

import ua.khpi.oop1.lab14.model.TableEntry;

/**
 * Поглиблений рівень A: форматування таблиці змінної ширини.
 * Таблиця будується у два проходи. Перший проходить за даними й визначає ширини стовпців, другий формує рядки. Стовпці відокремлені двома пробілами;
 * ID і назва вирівняні ліворуч, число — праворуч, завершальних пробілів немає.
 */
public final class TableFormatter {
    private static final String ID = "ID";
    private static final String NAME = "Назва";
    private static final String VALUE = "Значення";

    /**
     * Обчислює ширини стовпців.
     * Ширина стовпця дорівнює максимуму довжин його заголовка й усіх
     * значень стовпця; для числа довжина враховує знак.
     * @param rows масив записів; елементи після логічного розміру ігноруються
     * @param size логічний розмір масиву
     * @return масив із трьох ширин: ID, назва, значення
     */
    public int[] widths(TableEntry[] rows, int size) {
        check(rows, size);
        int[] w = {ID.length(), NAME.length(), VALUE.length()};
        for (int i = 0; i < size; i++) {
            w[0] = Math.max(w[0], rows[i].id().length());
            w[1] = Math.max(w[1], rows[i].name().length());
            w[2] = Math.max(w[2], Integer.toString(rows[i].value()).length());
        }
        return w;
    }

    /**
     * Формує багаторядковий текст таблиці.
     * Перший рядок містить заголовки. Для порожнього масиву повертається лише рядок заголовків.
     * @param rows масив записів; елементи після логічного розміру ігноруються
     * @param size логічний розмір масиву
     * @return текст таблиці без завершального переведення рядка
     * @throws IllegalArgumentException якщо {@code rows} дорівнює {@code null} або {@code size} виходить за межі масиву
     */
    public String format(TableEntry[] rows, int size) {
        int[] w = widths(rows, size);
        StringBuilder out = new StringBuilder();
        line(out, ID, NAME, VALUE, w);
        for (int i = 0; i < size; i++) {
            out.append('\n');
            line(out, rows[i].id(), rows[i].name(), Integer.toString(rows[i].value()), w);
        }
        return out.toString();
    }

    private void check(TableEntry[] rows, int size) {
        if (rows == null) {
            throw new IllegalArgumentException("масив записів дорівнює null");
        }
        if (size < 0 || size > rows.length) {
            throw new IllegalArgumentException("логічний розмір виходить за межі масиву");
        }
        for (int i = 0; i < size; i++) {
            if (rows[i] == null) {
                throw new IllegalArgumentException("запис на позиції " + i + " дорівнює null");
            }
        }
    }

    private void line(StringBuilder out, String id, String name, String value, int[] w) {
        out.append(padRight(id, w[0])).append("  ")
                .append(padRight(name, w[1])).append("  ")
                .append(padLeft(value, w[2]));
    }

    private String padRight(String s, int width) {
        StringBuilder b = new StringBuilder(s);
        while (b.length() < width) {
            b.append(' ');
        }
        return b.toString();
    }

    private String padLeft(String s, int width) {
        StringBuilder b = new StringBuilder();
        for (int i = s.length(); i < width; i++) {
            b.append(' ');
        }
        return b.append(s).toString();
    }
}