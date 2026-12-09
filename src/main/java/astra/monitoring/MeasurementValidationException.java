package astra.monitoring;

/**
 * Thrown when a measurement value is outside the possible range.
 */
public class MeasurementValidationException extends Exception {
    public MeasurementValidationException(String message) {
        super(message);
    }
}