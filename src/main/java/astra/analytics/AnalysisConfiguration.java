package astra.analytics;

import astra.model.enums.MeasurementType;

import java.time.Duration;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Stores technical configuration parameters for the analytics module.
 *
 * These settings control statistical processing and data quality checks.
 * They are not clinical diagnostic thresholds.
 */

public final class AnalysisConfiguration {

    private final Map<MeasurementType, Duration> expectedIntervals;

    private final int minimumSampleCount;
    private final int movingAverageWindow;

    private final Duration initialBaselinePeriod;
    private final Duration adaptiveBaselineWindow;
    private final Duration adaptiveBaselineUpdateInterval;

    private final double zScoreThreshold;
    private final int persistenceMinimumConsecutiveDeviations;

    public AnalysisConfiguration(
            Map<MeasurementType, Duration> expectedIntervals,
            int minimumSampleCount,
            int movingAverageWindow,
            Duration initialBaselinePeriod,
            Duration adaptiveBaselineWindow,
            Duration adaptiveBaselineUpdateInterval,
            double zScoreThreshold,
            int persistenceMinimumConsecutiveDeviations
    ) {

        if (expectedIntervals == null) {
            throw new IllegalArgumentException(
                    "Expected intervals cannot be null."
            );
        }

        EnumMap<MeasurementType, Duration> intervalCopy =
                new EnumMap<>(MeasurementType.class);

        for (MeasurementType type : MeasurementType.values()) {

            Duration interval = expectedIntervals.get(type);

            if (interval == null || interval.isZero() || interval.isNegative()) {
                throw new IllegalArgumentException(
                        "A positive expected interval must be defined for "
                                + type
                );
            }

            intervalCopy.put(type, interval);
        }

        if (minimumSampleCount < 2) {
            throw new IllegalArgumentException(
                    "Minimum sample count must be at least 2."
            );
        }

        if (movingAverageWindow < 1) {
            throw new IllegalArgumentException(
                    "Moving average window must be positive."
            );
        }

        if (initialBaselinePeriod == null
                || initialBaselinePeriod.isZero()
                || initialBaselinePeriod.isNegative()) {
            throw new IllegalArgumentException(
                    "Initial baseline period must be positive."
            );
        }

        if (adaptiveBaselineWindow == null
                || adaptiveBaselineWindow.isZero()
                || adaptiveBaselineWindow.isNegative()) {
            throw new IllegalArgumentException(
                    "Adaptive baseline window must be positive."
            );
        }

        if (adaptiveBaselineUpdateInterval == null
                || adaptiveBaselineUpdateInterval.isZero()
                || adaptiveBaselineUpdateInterval.isNegative()) {
            throw new IllegalArgumentException(
                    "Adaptive baseline update interval must be positive."
            );
        }

        if (!Double.isFinite(zScoreThreshold) || zScoreThreshold <= 0) {
            throw new IllegalArgumentException(
                    "Z-score threshold must be a positive finite number."
            );
        }

        if (persistenceMinimumConsecutiveDeviations < 1) {
            throw new IllegalArgumentException(
                    "Persistence threshold must be positive."
            );
        }

        this.expectedIntervals =
                Collections.unmodifiableMap(intervalCopy);

        this.minimumSampleCount = minimumSampleCount;
        this.movingAverageWindow = movingAverageWindow;

        this.initialBaselinePeriod = initialBaselinePeriod;
        this.adaptiveBaselineWindow = adaptiveBaselineWindow;
        this.adaptiveBaselineUpdateInterval =
                adaptiveBaselineUpdateInterval;

        this.zScoreThreshold = zScoreThreshold;
        this.persistenceMinimumConsecutiveDeviations =
                persistenceMinimumConsecutiveDeviations;
    }

    /**
     * Creates the default demonstration configuration.
     *
     * Expected intervals are technical assumptions for the simulation,
     * not medical monitoring recommendations.
     */
    public static AnalysisConfiguration createDefault() {

        Map<MeasurementType, Duration> intervals =
                new EnumMap<>(MeasurementType.class);

        intervals.put(MeasurementType.HEART_RATE,
                Duration.ofMinutes(5));

        intervals.put(MeasurementType.SPO2,
                Duration.ofMinutes(5));

        intervals.put(MeasurementType.SYSTOLIC_BP,
                Duration.ofMinutes(30));

        intervals.put(MeasurementType.DIASTOLIC_BP,
                Duration.ofMinutes(30));

        intervals.put(MeasurementType.BLOOD_GLUCOSE,
                Duration.ofHours(4));

        intervals.put(MeasurementType.BODY_TEMPERATURE,
                Duration.ofMinutes(30));

        intervals.put(MeasurementType.SLEEP_DURATION,
                Duration.ofHours(24));

        return new AnalysisConfiguration(
                intervals,
                5,
                5,
                Duration.ofDays(7),
                Duration.ofDays(7),
                Duration.ofDays(1),
                2.5,
                3
        );
    }

    public Duration getExpectedInterval(MeasurementType type) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Measurement type cannot be null."
            );
        }

        return expectedIntervals.get(type);
    }

    public Map<MeasurementType, Duration> getExpectedIntervals() {
        return expectedIntervals;
    }

    public int getMinimumSampleCount() {
        return minimumSampleCount;
    }

    public int getMovingAverageWindow() {
        return movingAverageWindow;
    }

    public Duration getInitialBaselinePeriod() {
        return initialBaselinePeriod;
    }

    public Duration getAdaptiveBaselineWindow() {
        return adaptiveBaselineWindow;
    }

    public Duration getAdaptiveBaselineUpdateInterval() {
        return adaptiveBaselineUpdateInterval;
    }

    public double getZScoreThreshold() {
        return zScoreThreshold;
    }

    public int getPersistenceMinimumConsecutiveDeviations() {
        return persistenceMinimumConsecutiveDeviations;
    }
}
