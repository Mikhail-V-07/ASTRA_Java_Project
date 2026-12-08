package astra.analytics.result;

import astra.analytics.enums.DataQualityStatus;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Stores technical data quality analysis results.
 */
public final class DataQualityResult {

    private final DataQualityStatus status;

    private final int sampleCount;
    private final int missingIntervals;

    private final Duration expectedInterval;
    private final LocalDateTime lastMeasurementAt;

    private final boolean stale;
    private final boolean sufficientSamples;

    public DataQualityResult(
            DataQualityStatus status,
            int sampleCount,
            int missingIntervals,
            Duration expectedInterval,
            LocalDateTime lastMeasurementAt,
            boolean stale,
            boolean sufficientSamples
    ) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Data quality status cannot be null."
            );
        }

        if (sampleCount < 0 || missingIntervals < 0) {
            throw new IllegalArgumentException(
                    "Sample count and missing intervals cannot be negative."
            );
        }

        if (expectedInterval == null
                || expectedInterval.isZero()
                || expectedInterval.isNegative()) {
            throw new IllegalArgumentException(
                    "Expected interval must be positive."
            );
        }

        if ((sampleCount == 0) != (lastMeasurementAt == null)) {
            throw new IllegalArgumentException(
                    "Last measurement timestamp does not match sample count."
            );
        }

        if (sufficientSamples && sampleCount < 2) {
            throw new IllegalArgumentException(
                    "Sufficient sample count requires at least two samples."
            );
        }

        if (stale && sampleCount == 0) {
            throw new IllegalArgumentException(
                    "An empty series cannot be marked as stale."
            );
        }

        this.status = status;
        this.sampleCount = sampleCount;
        this.missingIntervals = missingIntervals;
        this.expectedInterval = expectedInterval;
        this.lastMeasurementAt = lastMeasurementAt;
        this.stale = stale;
        this.sufficientSamples = sufficientSamples;
    }

    public DataQualityStatus getStatus() {
        return status;
    }

    public int getSampleCount() {
        return sampleCount;
    }

    public int getMissingIntervals() {
        return missingIntervals;
    }

    public Duration getExpectedInterval() {
        return expectedInterval;
    }

    public LocalDateTime getLastMeasurementAt() {
        return lastMeasurementAt;
    }

    public boolean isStale() {
        return stale;
    }

    public boolean hasSufficientSamples() {
        return sufficientSamples;
    }
}