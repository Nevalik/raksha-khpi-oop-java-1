package ua.khpi.oop1.lab13;

/**
 * Датчик: рядковий ідентифікатор, показ і ознака справності.
 */
final class Sensor {
    private final String id;
    private final double value;
    private final boolean isValid;



    /**
     * Створює датчик із перевіркою вхідних даних.
     *
     * @param id      ідентифікатор, не {@code null} і не порожній
     * @param value   показ датчика, скінченне число
     * @param isValid {@code true}, якщо датчик справний
     * @throws IllegalArgumentException якщо {@code id} дорівнює {@code null} або порожній, або {@code value} є {@code NaN} чи нескінченним
     */

    Sensor(String id, double value, boolean isValid) {
        if (id == null || id.isBlank())  {
            throw new IllegalArgumentException("недопустиме значення id");
        }
        if (Double.isInfinite(value)) {
            throw new IllegalArgumentException("value має бути скінченним числом");
        }
        this.id = id;
        this.value = value;
        this.isValid = isValid;
    }


    /**
     * @return ідентифікатор датчика
     */
    String id(){
        return id;
    }
    /**
     * @return значення датчика
     */
    double value(){
        return value;
    }

    /**
     * @return справність датчика
     */
    boolean isValid(){
        return isValid;
    }
}





























































