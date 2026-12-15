package shipnet.model;

/**
 * Small helper used by the model classes so that every constructor and setter
 * rejects invalid values in the same way (with IllegalArgumentException).
 */
final class Validator {

    private Validator() {
    }

    static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
        return value.trim();
    }

    static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value;
    }

    static int requireIntInRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                    fieldName + " must be between " + min + " and " + max + ".");
        }
        return value;
    }

    static double requireDoubleInRange(double value, double min, double max, String fieldName) {
        // written this way so that NaN is rejected too
        if (!(value >= min && value <= max)) {
            throw new IllegalArgumentException(
                    fieldName + " must be between " + min + " and " + max + ".");
        }
        return value;
    }
}
