package astra.analytics;

import astra.model.enums.MeasurementType;

/**
 * Stores demonstration limits and classification rules
 * for a specific health indicator.
 */

public class IndicatorProfile {

    private final MeasurementType type;

    private final double minimumPossible;
    private final double maximumPossible;

    private final double criticalLow;
    private final double warningLow;

    private final double warningHigh;
    private final double criticalHigh;

    private final double meaningfulChange;

    public IndicatorProfile(
            MeasurementType type,
            double minimumPossible,
            double maximumPossible,
            double criticalLow,
            double warningLow,
            double warningHigh,
            double criticalHigh,
            double meaningfulChange
    ) {
        this.type = type;
        this.minimumPossible = minimumPossible;
        this.maximumPossible = maximumPossible;
        this.criticalLow = criticalLow;
        this.warningLow = warningLow;
        this.warningHigh = warningHigh;
        this.criticalHigh = criticalHigh;
        this.meaningfulChange = meaningfulChange;
    }

    /**
     * Returns the profile for a specific measurement type.
     */
    public static IndicatorProfile forType(MeasurementType type) {

        switch (type) {

            case HEART_RATE:
                return new IndicatorProfile(
                        type, 20, 250,
                        41, 51,
                        100, 130,
                        5
                );

            case SPO2:
                return new IndicatorProfile(
                        type, 50, 100,
                        92, 96,
                        101, 101,
                        1
                );

            case SYSTOLIC_BP:
                return new IndicatorProfile(
                        type, 50, 260,
                        91, 101,
                        139, 180,
                        5
                );

            case DIASTOLIC_BP:
                return new IndicatorProfile(
                        type, 30, 160,
                        51, 60,
                        89, 120,
                        5
                );

            case BLOOD_GLUCOSE:
                return new IndicatorProfile(
                        type, 20, 600,
                        54, 70,
                        180, 250,
                        10
                );

            case BODY_TEMPERATURE:
                return new IndicatorProfile(
                        type, 30, 43,
                        35.1, 36.1,
                        38.0, 39.0,
                        0.3
                );

            case SLEEP_DURATION:
                return new IndicatorProfile(
                        type, 0, 24,
                        5, 7,
                        25, 25,
                        0.5
                );

            default:
                throw new IllegalArgumentException(
                        "Unknown measurement type"
                );
        }
    }

    /**
     * Checks whether a value is inside the possible range.
     */
    public boolean isPlausible(double value) {
        return Double.isFinite(value)
                && value >= minimumPossible
                && value <= maximumPossible;
    }

    /**
     * Classifies a measurement using demonstration limits.
     */
    public ValueStatus classify(double value) {

        if (type == MeasurementType.BODY_TEMPERATURE) {

            if (value < criticalLow) {
                return ValueStatus.CRITICAL_LOW;
            }

            if (value < warningLow) {
                return ValueStatus.WARNING_LOW;
            }

            if (value >= criticalHigh) {
                return ValueStatus.CRITICAL_HIGH;
            }

            if (value > warningHigh) {
                return ValueStatus.WARNING_HIGH;
            }

            return ValueStatus.NORMAL;
        }

        if (value < criticalLow) {
            return ValueStatus.CRITICAL_LOW;
        }

        if (value < warningLow) {
            return ValueStatus.WARNING_LOW;
        }

        if (value > criticalHigh) {
            return ValueStatus.CRITICAL_HIGH;
        }

        if (value > warningHigh) {
            return ValueStatus.WARNING_HIGH;
        }

        return ValueStatus.NORMAL;
    }

    public MeasurementType getType() {
        return type;
    }

    public double getMeaningfulChange() {
        return meaningfulChange;
    }
}