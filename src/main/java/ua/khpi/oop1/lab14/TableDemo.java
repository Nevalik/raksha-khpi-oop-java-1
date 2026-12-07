package ua.khpi.oop1.lab14;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import ua.khpi.oop1.lab14.model.TableEntry;
import ua.khpi.oop1.lab14.ui.TableFormatter;

/**
 * Демонстрація поглибленого рівня A: задані та граничні випадки таблиці.
 * Виводить ширини стовпців і таблиці для прикладу із завдання, порожнього масиву та власного граничного набору.
 */
public final class TableDemo {
    private TableDemo() { }

    /**
     * Запускає перевірки та друкує результати.
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        TableFormatter formatter = new TableFormatter();

        TableEntry[] sample = {new TableEntry("A1", "CPU", -4),
                new TableEntry("B20", "Порт", 12)};
        int[] w = formatter.widths(sample, 2);
        out.println("ширини: " + w[0] + ", " + w[1] + ", " + w[2]);
        out.println(formatter.format(sample, 2));

        out.println(" порожній масив ");
        out.println(formatter.format(new TableEntry[0], 0));

        out.println(" власний граничний набір: порожня назва, Integer.MIN_VALUE, запис після розміру ");
        TableEntry[] edge = {new TableEntry("X", "", Integer.MIN_VALUE),
                new TableEntry("LONGID", "N", 0), new TableEntry("SPARE", "SPARE", 9)};
        w = formatter.widths(edge, 2);
        out.println("ширини: " + w[0] + ", " + w[1] + ", " + w[2]);
        out.println(formatter.format(edge, 2));
    }
}