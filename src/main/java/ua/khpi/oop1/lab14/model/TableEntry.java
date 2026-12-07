package ua.khpi.oop1.lab14.model;

/**
 * Готовий запис для табличного звіту: текстові ID і назва та ціле значення.
 * Клас незмінний. Текстові поля не можуть бути {@code null}; порожній рядок допускається.
 */
public final class TableEntry {
    private final String id;
    private final String name;
    private final int value;

    /**
     * Створює запис.
     * @param id текстовий ідентифікатор
     * @param name назва (може бути порожньою)
     * @param value ціле значення (може бути від'ємним)
     * @throws IllegalArgumentException якщо {@code id} або {@code name} дорівнює {@code null}
     */
    public TableEntry(String id, String name, int value) {
        if (id == null || name == null) {
            throw new IllegalArgumentException("id і назва не можуть бути null");
        }
        this.id = id;
        this.name = name;
        this.value = value;
    }

    /**
     * Повертає ідентифікатор.
     * @return текстовий ID
     */
    public String id() {
        return id;
    }

    /**
     * Повертає назву.
     * @return назва запису
     */
    public String name() {
        return name;
    }

    /**
     * Повертає числове значення.
     * @return ціле значення із урахуванням знака
     */
    public int value() {
        return value;
    }
}