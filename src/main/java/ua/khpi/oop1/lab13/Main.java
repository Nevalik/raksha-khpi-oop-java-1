package ua.khpi.oop1.lab13;

import java.util.Arrays;

/**
 * Варіант 1: сервіс датчиків із пошуком за ідентифікатором і середнім справних показів;
 * поглиблений рівень A (відбір показів за межами допустимого діапазону).
 */
public class Main {
    /**
     * Формує текстове подання ідентифікаторів усього масиву.
     * Вільні комірки позначаються словом {@code null}. Приклад: {@code [A, B, C, null, null]}.
     *
     * @param data масив датчиків
     * @return рядок вигляду {@code [id, id, null, ...]}
     */
    static String ids(Sensor[] data) {
        StringBuilder sb = new StringBuilder("[");
        for (int index = 0; index < data.length; index++) {
            if (index > 0) {
                sb.append(", ");
            }
            if (data[index] == null) {
                sb.append("null");
            } else {
                sb.append(data[index].id());
            }
        }
        return sb.append(']').toString();
    }

    /**
     * Виводить результат однієї перевірки й оновлює лічильники.
     *
     * @param name      назва перевірки
     * @param condition {@code true}, якщо перевірка пройдена
     * @param result    лічильники: {@code result[0]} - пройдені,
     *                  {@code result[1]} - не пройдені перевірки
     */
    static void check(String name, boolean condition, int[] result) {
        if (condition) {
            result[0]++;
            System.out.println("OK    " + name);
        } else {
            result[1]++;
            System.out.println("FAIL  " + name);
        }
    }

    /**
     * Порівнює два масиви за посиланнями в тому самому порядку.
     *
     * @param first  перший масив
     * @param second другий масив
     * @return {@code true}, якщо довжини однакові й усі посилання збігаються
     */
    static boolean sameRefs(Sensor[] first, Sensor[] second) {
        if (first.length != second.length) {
            return false;
        }
        for (int index = 0; index < first.length; index++) {
            if (first[index] != second[index]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Запускає всі перевірки.
     * Наприкінці виводить кількість пройдених і не пройдених перевірок.
     *
     * @param args аргументи командного рядка не використовуються
     */
    public static void main(String[] args) {
        int[] result = new int[2];

        // Обов'язковий рівень: пошук датчика за ідентифікатором і середній справний показ
        Sensor[] data = new Sensor[5];
        data[0] = new Sensor("A", 10.0, true);
        data[1] = new Sensor("B", 99.0, false);
        data[2] = new Sensor("C", 20.0, true);
        int size = 3;
        System.out.println("Масив: " + ids(data) + " size=" + size);

        Sensor found = SensorService.findById(data, size, "B");
        System.out.println("findById(\"B\"): id=" + found.id() + ", value=" + found.value()
                + ", valid=" + found.isValid());
        System.out.println("findById(\"Z\"): " + SensorService.findById(data, size, "Z"));
        check("findById існуючого B: той самий об'єкт, 99.0, несправний",
                found == data[1] && found.value() == 99.0 && !found.isValid(), result);
        check("findById відсутнього Z", SensorService.findById(data, size, "Z") == null, result);
        check("findById при size=0", SensorService.findById(data, 0, "A") == null, result);
        check("findById: порожній масив", SensorService.findById(new Sensor[0], 0, "A") == null, result);
        check("findById першого елемента A", SensorService.findById(data, size, "A") == data[0], result);
        check("findById останнього елемента C", SensorService.findById(data, size, "C") == data[2], result);
        check("findById: id = null у запиті", SensorService.findById(data, size, null) == null, result);

        Sensor[] dupIds = { new Sensor("A", 1.0, true), new Sensor("A", 2.0, true) };
        check("findById: дублікати, перший збіг", SensorService.findById(dupIds, 2, "A") == dupIds[0], result);

        double average = SensorService.avgValid(data, size);
        System.out.println("Середнє справних (A:10, C:20; B:99 несправний): " + average);
        check("avgValid = 15.0", average == 15.0, result);
        check("avgValid при size=0: NaN", Double.isNaN(SensorService.avgValid(data, 0)), result);
        check("avgValid: порожній масив, NaN", Double.isNaN(SensorService.avgValid(new Sensor[0], 0)), result);

        Sensor[] allFaulty = { new Sensor("X", 5.0, false), new Sensor("Y", 7.0, false) };
        check("avgValid: усі несправні, NaN", Double.isNaN(SensorService.avgValid(allFaulty, 2)), result);

        // елемент поза size не переглядається
        data[size] = new Sensor("D", 1000.0, true);
        check("елемент поза size не знайдено", SensorService.findById(data, size, "D") == null, result);
        check("елемент поза size не в середньому", SensorService.avgValid(data, size) == 15.0, result);
        check("size=4: елемент D уже в логічній частині", SensorService.findById(data, 4, "D") == data[3], result);
        data[size] = null;

        Sensor[] nullReserve = { new Sensor("A", 10.0, true), null };
        check("null у резерві не заважає findById", SensorService.findById(nullReserve, 1, "A") == nullReserve[0],
                result);
        check("null у резерві не заважає avgValid", SensorService.avgValid(nullReserve, 1) == 10.0, result);

        // Незмінність входу
        Sensor[] copy = Arrays.copyOf(data, data.length);
        SensorService.findById(data, size, "C");
        SensorService.avgValid(data, size);
        check("вхідний масив не змінено після findById і avgValid", sameRefs(copy, data), result);
        check("стан датчиків не змінено (A:10.0, B:99.0, C:20.0)",
                data[0].value() == 10.0 && data[1].value() == 99.0 && data[2].value() == 20.0
                        && data[0].isValid() && !data[1].isValid() && data[2].isValid(), result);

        // Поглиблений рівень A: відбір показів за межами допустимого діапазону
        System.out.println();
        System.out.println("Поглиблений рівень A");

        Sensor[] log = {
                new Sensor("S1", 7.0, true), new Sensor("S2", 10.0, true), new Sensor("S3", 23.0, true),
                new Sensor("S4", 20.0, true), new Sensor("S5", 2.0, true)
        };
        Sensor[] logCopy = Arrays.copyOf(log, log.length);
        int logSize = 4;
        System.out.println("До:    " + ids(log) + " size=" + logSize + ", межі [10.0; 20.0]");
        StringBuilder trace = new StringBuilder();
        Sensor[] selected = OutOfRangeService.selectOutOfRangeTraced(log, logSize, 10.0, 20.0, trace);
        System.out.println("Проміжні кроки:");
        System.out.print(trace);
        double deviation = OutOfRangeService.totalDeviation(log, logSize, 10.0, 20.0);
        System.out.println("Після: " + ids(selected) + ", сума відхилень=" + deviation);
        check("A: відібрано S1 і S3 у початковому порядку",
                selected.length == 2 && selected[0] == log[0] && selected[1] == log[2], result);
        check("A: сума відхилень = 6.0", deviation == 6.0, result);
        check("A: вхід не змінено", sameRefs(logCopy, log), result);

        check("A: порожня частина: масив довжини 0 і сума 0.0",
                OutOfRangeService.selectOutOfRange(log, 0, 10.0, 20.0).length == 0
                        && OutOfRangeService.totalDeviation(log, 0, 10.0, 20.0) == 0.0, result);
        check("A: порожній масив",
                OutOfRangeService.selectOutOfRange(new Sensor[0], 0, 10.0, 20.0).length == 0, result);

        Sensor[] inside = { new Sensor("I1", 10.0, true), new Sensor("I2", 15.0, true), new Sensor("I3", 20.0, true) };
        check("A: немає відхилень (значення на межах допустимі)",
                OutOfRangeService.selectOutOfRange(inside, 3, 10.0, 20.0).length == 0
                        && OutOfRangeService.totalDeviation(inside, 3, 10.0, 20.0) == 0.0, result);

        Sensor[] all = { new Sensor("W1", 1.0, true), new Sensor("W2", 2.0, true), new Sensor("W3", 30.0, true) };
        Sensor[] allSelected = OutOfRangeService.selectOutOfRange(all, 3, 10.0, 20.0);
        check("A: усі відхилення, порядок збережено, сума 27.0",
                allSelected.length == 3 && allSelected[0] == all[0] && allSelected[2] == all[2]
                        && OutOfRangeService.totalDeviation(all, 3, 10.0, 20.0) == 27.0, result);

        Sensor[] point = { new Sensor("E1", 5.0, true), new Sensor("E2", 4.0, true), new Sensor("E3", 6.0, true) };
        Sensor[] pointSelected = OutOfRangeService.selectOutOfRange(point, 3, 5.0, 5.0);
        check("A: low == high: відібрано E2 і E3, сума 2.0",
                pointSelected.length == 2 && pointSelected[0] == point[1] && pointSelected[1] == point[2]
                        && OutOfRangeService.totalDeviation(point, 3, 5.0, 5.0) == 2.0, result);

        check("A: size=5 бере й останній елемент S5, сума 14.0",
                OutOfRangeService.selectOutOfRange(log, 5, 10.0, 20.0).length == 3
                        && OutOfRangeService.totalDeviation(log, 5, 10.0, 20.0) == 14.0, result);

        // Недопустимі дані та недопустимий стан
        System.out.println();
        System.out.println("Помилки");

        boolean thrown;

        thrown = false;
        try {
            new Sensor(null, 1.0, true);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Sensor: id = null відхилено", thrown, result);

        thrown = false;
        try {
            new Sensor("   ", 1.0, true);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Sensor: порожній id відхилено", thrown, result);

        thrown = false;
        try {
            new Sensor("A", Double.NaN, true);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Sensor: NaN відхилено", thrown, result);

        thrown = false;
        try {
            new Sensor("A", Double.POSITIVE_INFINITY, true);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Sensor: нескінченність відхилена", thrown, result);

        thrown = false;
        try {
            SensorService.findById(data, -1, "A");
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("findById: size < 0", thrown, result);

        thrown = false;
        try {
            SensorService.findById(data, data.length + 1, "A");
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("findById: size > length", thrown, result);

        thrown = false;
        try {
            SensorService.findById(null, 0, "A");
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("findById: масив null", thrown, result);

        thrown = false;
        try {
            Sensor[] hole = { new Sensor("A", 1.0, true), null, new Sensor("C", 2.0, true) };
            SensorService.findById(hole, 3, "C");
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("findById: null у логічній частині", thrown, result);

        thrown = false;
        try {
            Sensor[] holeAfterMatch = { new Sensor("A", 1.0, true), null };
            SensorService.findById(holeAfterMatch, 2, "A");
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("findById: null після збігу теж відхиляється", thrown, result);

        thrown = false;
        try {
            Sensor[] hole = { new Sensor("A", 1.0, true), null, new Sensor("C", 2.0, true) };
            SensorService.avgValid(hole, 3);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("avgValid: null у логічній частині", thrown, result);

        thrown = false;
        try {
            Sensor[] huge = { new Sensor("M1", Double.MAX_VALUE, true), new Sensor("M2", Double.MAX_VALUE, true) };
            SensorService.avgValid(huge, 2);
        } catch (ArithmeticException e) {
            thrown = true;
        }
        check("avgValid: переповнення суми (2 x Double.MAX_VALUE)", thrown, result);

        thrown = false;
        try {
            OutOfRangeService.selectOutOfRange(log, 4, 20.0, 10.0);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("A: low > high", thrown, result);

        thrown = false;
        try {
            OutOfRangeService.totalDeviation(log, 4, 20.0, 10.0);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("A: total, low > high", thrown, result);

        thrown = false;
        try {
            OutOfRangeService.selectOutOfRange(log, 4, Double.NaN, 20.0);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("A: low = NaN", thrown, result);

        thrown = false;
        try {
            OutOfRangeService.selectOutOfRange(log, log.length + 1, 10.0, 20.0);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("A: size > length", thrown, result);

        thrown = false;
        try {
            OutOfRangeService.selectOutOfRange(null, 0, 10.0, 20.0);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("A: масив null", thrown, result);

        thrown = false;
        try {
            Sensor[] hole = { new Sensor("A", 1.0, true), null, new Sensor("C", 2.0, true) };
            OutOfRangeService.selectOutOfRange(hole, 3, 10.0, 20.0);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("A: null у логічній частині", thrown, result);

        thrown = false;
        try {
            Sensor[] extreme = { new Sensor("X1", -Double.MAX_VALUE, true) };
            OutOfRangeService.totalDeviation(extreme, 1, Double.MAX_VALUE, Double.MAX_VALUE);
        } catch (ArithmeticException e) {
            thrown = true;
        }
        check("A: переповнення одного відхилення", thrown, result);

        thrown = false;
        try {
            Sensor[] hugeLog = { new Sensor("H1", -1e308, true), new Sensor("H2", -1e308, true) };
            OutOfRangeService.totalDeviation(hugeLog, 2, 0.0, 0.0);
        } catch (ArithmeticException e) {
            thrown = true;
        }
        check("A: переповнення суми відхилень (2 x 1e308)", thrown, result);

        System.out.println();
        System.out.println("Пройдено: " + result[0] + ", помилок: " + result[1]);
        if (result[1] > 0) {
            System.exit(1);
        }
    }
}