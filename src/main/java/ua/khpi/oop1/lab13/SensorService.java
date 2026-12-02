package ua.khpi.oop1.lab13;

/**
 * Варіант 1.
 * Не має власного стану: масив і логічний розмір передаються параметрами.
 * Жодна операція не змінює вхідний масив і самі датчики.
 */
final class SensorService {
    private SensorService() {
    }

    /**
     * Перевіряє масив і логічний розмір до будь-якого обчислення.
     * Усі комірки sensors[0..logicalSize) мають містити об'єкти;
     * комірки після logicalSize не переглядаються.
     */
    private static void validateInput(Sensor[] sensors, int logicalSize) {
        if (sensors == null) {
            throw new IllegalArgumentException("масив датчиків дорівнює null");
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
     * Шукає датчик за ідентифікатором.
     * Повертає перший збіг. Порожня логічна частина дає {@code null}.
     * @param sensors     масив датчиків
     * @param logicalSize кількість зайнятих комірок, 0 &le; logicalSize &le; sensors.length
     * @param id          шуканий ідентифікатор
     * @return перший знайдений датчик або {@code null}
     * @throws IllegalArgumentException якщо масив {@code null}, розмір поза межами або в логічній частині є {@code null}
     */
    static Sensor findById(Sensor[] sensors, int logicalSize, String id) {
        validateInput(sensors, logicalSize);
        for (int index = 0; index < logicalSize; index++) {
            if (sensors[index].id().equals(id)) {
                return sensors[index];
            }
        }
        return null;
    }

    /**
     * Обчислює середнє значення показів справних датчиків.
     * Якщо справних датчиків немає (зокрема logicalSize == 0), повертає {@link Double#NaN} як ознаку відсутності середнього.
     * Середнє скінченних чисел завжди скінченне, тому переповнення проміжної суми не є помилкою:
     * якщо звичайна сума виходить за межі double, середнє обчислюється як сума доданків value / count.
     * @param sensors     масив датчиків
     * @param logicalSize кількість зайнятих комірок, 0 &le; logicalSize &le; sensors.length
     * @return середнє справних показів або {@code NaN}, якщо справних немає
     * @throws IllegalArgumentException якщо масив {@code null}, розмір поза межами або в логічній частині є {@code null}
     */
    static double avgValid(Sensor[] sensors, int logicalSize) {
        validateInput(sensors, logicalSize);
        double sum = 0.0;
        int count = 0;
        for (int index = 0; index < logicalSize; index++) {
            if (sensors[index].isValid()) {
                sum += sensors[index].value();
                count++;
            }
        }
        if (count == 0) {
            return Double.NaN;
        }
        if (Double.isFinite(sum)) {
            return sum / count;
        }
        // Проміжна сума переповнила double, хоча середнє скінченне: ділимо кожен доданок на count.
        // Кожен доданок за модулем не перевищує найбільший показ, тому часткові суми теж скінченні.
        double scaledSum = 0.0;
        for (int index = 0; index < logicalSize; index++) {
            if (sensors[index].isValid()) {
                scaledSum += sensors[index].value() / count;
            }
        }
        return scaledSum;
    }
}