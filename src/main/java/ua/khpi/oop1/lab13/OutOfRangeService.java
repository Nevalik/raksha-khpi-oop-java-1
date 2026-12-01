package ua.khpi.oop1.lab13;

/**
 * Завдання A: відбір показів за межами замкненого інтервалу [L, H].
 * Сервіс не має власного стану. Вхідний масив і датчики не змінюються.
 */
final class OutOfRangeService {
    private OutOfRangeService() {
    }

    /**
     * Перевіряє вхід до будь-якого обчислення і відсутність null у зайнятій частині sensors[0..logicalSize).
     */
    private static void validateInput(Sensor[] sensors, int logicalSize, double low, double high) {
        if (sensors == null) {
            throw new IllegalArgumentException("масив датчиків дорівнює null");
        }
        if (!Double.isFinite(low) || !Double.isFinite(high)) {
            throw new IllegalArgumentException("межі мають бути скінченними: low=" + low + ", high=" + high);
        }
        if (low > high) {
            throw new IllegalArgumentException("нижня межа " + low + " більша за верхню " + high);
        }
        if (logicalSize < 0 || logicalSize > sensors.length) {
            throw new IllegalArgumentException("недопустимий логічний розмір " + logicalSize + ": має бути від 0 до " + sensors.length);
        }
        for (int index = 0; index < logicalSize; index++) {
            requireElement(sensors[index], index);
        }
    }

    private static Sensor requireElement(Sensor sensor, int index) {
        if (sensor == null) {
            throw new IllegalArgumentException("датчик з індексом " + index + " не встановлено (null)");
        }
        return sensor;
    }

    /**
     * Значення на межах (x == low або x == high) допустимі.
     */
    private static boolean isOutOfRange(double value, double low, double high) {
        return value < low || value > high;
    }

    /**
     * Відбирає датчики, покази яких виходять за межі [low, high].
     * @param sensors     масив датчиків
     * @param logicalSize кількість зайнятих комірок, 0 &le; logicalSize &le; sensors.length
     * @param low         нижня межа, скінченна
     * @param high        верхня межа, скінченна, low &le; high
     * @return новий масив посилань на датчики з показами поза інтервалом
     * @throws IllegalArgumentException якщо масив null, межі нескінченні/NaN або low &gt; high,
     *                                  розмір поза межами чи в логічній частині є null
     */
    static Sensor[] selectOutOfRange(Sensor[] sensors, int logicalSize, double low, double high) {
        return selectOutOfRangeTraced(sensors, logicalSize, low, high, null);
    }

    /**
     * Те саме, що {@link #selectOutOfRange}, але записує проміжні кроки обох проходів
     * (index, count, write) у {@code trace}. Якщо {@code trace == null}, кроки не записуються.
     *
     * @param sensors     масив датчиків
     * @param logicalSize кількість зайнятих комірок
     * @param low         нижня межа, скінченна
     * @param high        верхня межа, скінченна, low &le; high
     * @param trace       буфер для кроків або {@code null}
     * @return новий масив посилань на датчики з показами поза інтервалом
     * @throws IllegalArgumentException якщо вхід недопустимий (див. selectOutOfRange)
     */
    static Sensor[] selectOutOfRangeTraced(Sensor[] sensors, int logicalSize, double low, double high, StringBuilder trace) {
        validateInput(sensors, logicalSize, low, high);
        int count = 0;
        for (int index = 0; index < logicalSize; index++) {
            boolean out = isOutOfRange(sensors[index].value(), low, high);
            if (out) {
                count++;
            }
            if (trace != null) {
                trace.append("  прохід 1: index=").append(index)
                        .append(", value=").append(sensors[index].value())
                        .append(", поза діапазоном=").append(out)
                        .append(", count=").append(count).append('\n');
            }
        }
        Sensor[] result = new Sensor[count];
        int write = 0;
        for (int index = 0; index < logicalSize; index++) {
            if (isOutOfRange(sensors[index].value(), low, high)) {
                result[write++] = sensors[index];
                if (trace != null) {
                    trace.append("  прохід 2: index=").append(index)
                            .append(", записано ").append(sensors[index].id())
                            .append(", write=").append(write).append('\n');
                }
            }
        }
        if (trace != null) {
            trace.append("  write=").append(write).append(", result.length=").append(result.length).append('\n');
        }
        return result;
    }

    /**
     * Обчислює суму відхилень показів від інтервалу [low, high]:
     * для x &lt; low додається low - x, для x &gt; high додається x - high, для решти 0.
     * Якщо одне відхилення або сума виходить за межі скінченних чисел — ArithmeticException.
     *
     * @param sensors     масив датчиків
     * @param logicalSize кількість зайнятих комірок, 0 &le; logicalSize &le; sensors.length
     * @param low         нижня межа, скінченна
     * @param high        верхня межа, скінченна, low &le; high
     * @return сума відхилень (0.0, якщо відхилень немає)
     * @throws IllegalArgumentException якщо вхід недопустимий (див. selectOutOfRange)
     * @throws ArithmeticException      якщо відхилення або сума переповнює double
     */
    static double totalDeviation(Sensor[] sensors, int logicalSize, double low, double high) {
        validateInput(sensors, logicalSize, low, high);
        double sum = 0.0;
        for (int index = 0; index < logicalSize; index++) {
            double value = sensors[index].value();
            if (isOutOfRange(value, low, high)) {
                double deviation = value < low ? low - value : value - high;
                if (!Double.isFinite(deviation)) {
                    throw new ArithmeticException("відхилення переповнює double (індекс " + index + ")");
                }
                sum += deviation;
                if (!Double.isFinite(sum)) {
                    throw new ArithmeticException("сума відхилень переповнює double (індекс " + index + ")");
                }
            }
        }
        return sum;
    }
}