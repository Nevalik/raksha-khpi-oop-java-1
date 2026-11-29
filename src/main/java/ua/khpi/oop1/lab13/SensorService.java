package ua.khpi.oop1.lab13;


final class SensorService {
    private SensorService() {
    }


    private static void validateInput(Sensor[] sensors, int logicalSize) {
        if (sensors == null) {
            throw new IllegalArgumentException("Масив датчиків дорівнює Null");
        }
        if (logicalSize < 0 || logicalSize > sensors.length)  {
            throw new IllegalArgumentException("Логічний розмір поза межами");
        }

        for (int index = 0; index < logicalSize; index++) {
            requireElement(sensors[index], index);
            }

    }

    private static Sensor requireElement(Sensor sensor, int index) {
        if (sensor == null) {
            throw new IllegalArgumentException("Датчик з індексом " + index + " не встановлено");
        }
        return sensor;
    }


    static Sensor findById(Sensor[] sensors, int logicalSize, String id) {
        validateInput(sensors, logicalSize);
        for (int index = 0; index < logicalSize; index++) {
            if (sensors[index].id().equals(id)) {
                return sensors[index];
                }
            }
        return null;
        }

    private static int countlValid(Sensor[] sensors, int logicalSize) {
        validateInput(sensors, logicalSize);
        int total = 0;
        for (int index = 0; index < logicalSize; index++) {
            if (sensors[index].isValid()) {
                total ++;
            }
        }
        return total;
    }

    private static double totalValidValue(Sensor[] sensors, int logicalSize) {
        validateInput(sensors, logicalSize);
        double sum = 0;
        for (int index = 0; index < logicalSize; index++) {
            if (sensors[index].isValid()) {
                sum +=sensors[index].value();
            }
            if (!Double.isFinite(sum)) {
                throw new ArithmeticException("переповнення загальної суми значень");
                }
    }
        return sum;
    }

    static double avgValue(Sensor[] sensors, int logicalSize) {
        if (totalValidValue(sensors, logicalSize) == 0) {
            return 0;
        }
        validateInput(sensors, logicalSize);
        return totalValidValue(sensors, logicalSize) / countlValid(sensors, logicalSize);
    }
}




