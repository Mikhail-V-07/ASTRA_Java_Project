package astra.analytics;

/**
 * Represents the classification of a measurement value.
 */
public enum ValueStatus {

    NORMAL,

    WARNING_LOW,
    WARNING_HIGH,

    CRITICAL_LOW,
    CRITICAL_HIGH
}