package astra.analytics.result;

import java.time.LocalDateTime;

/**
 * Stores initial and adaptive baseline calculation results.
 *
 * A baseline with zero samples is considered unavailable.
 */
public final class BaselineResult {

    private final double initialMean;
    private final double initialStandardDeviation;
    private final int initialSampleCount;
    private final LocalDateTime initialPeriodStart;
    private final LocalDateTime initialPeriodEnd;

    private final double adaptiveMean;
    private final double adaptiveStandardDeviation;
    private final int adaptiveSampleCount;
    private final LocalDateTime adaptiveUpdatedAt;

    public BaselineResult(
            double initialMean,
            double initialStandardDeviation,
            int initialSampleCount,
            LocalDateTime initialPeriodStart,
            LocalDateTime initialPeriodEnd,
            double adaptiveMean,
            double adaptiveStandardDeviation,
            int adaptiveSampleCount,
            LocalDateTime adaptiveUpdatedAt
    ) {

        validateBaseline(
                initialMean,
                initialStandardDeviation,
                initialSampleCount,
                "Initial"
        );

        validateBaseline(
                adaptiveMean,
                adaptiveStandardDeviation,
                adaptiveSampleCount,
                "Adaptive"
        );

        if (initialSampleCount > 0) {

            if (initialPeriodStart == null || initialPeriodEnd == null
                    || !initialPeriodStart.isBefore(initialPeriodEnd)) {
                throw new IllegalArgumentException(
                        "Initial baseline period is invalid."
                );
            }

        } else if (initialPeriodStart != null || initialPeriodEnd != null) {
            throw new IllegalArgumentException(
                    "Unavailable initial baseline cannot have a period."
            );
        }

        if (adaptiveSampleCount > 0 && adaptiveUpdatedAt == null) {
            throw new IllegalArgumentException(
                    "Adaptive baseline update timestamp is required."
            );
        }

        if (adaptiveSampleCount == 0 && adaptiveUpdatedAt != null) {
            throw new IllegalArgumentException(
                    "Unavailable adaptive baseline cannot have an update timestamp."
            );
        }

        this.initialMean = initialMean;
        this.initialStandardDeviation = initialStandardDeviation;
        this.initialSampleCount = initialSampleCount;
        this.initialPeriodStart = initialPeriodStart;
        this.initialPeriodEnd = initialPeriodEnd;

        this.adaptiveMean = adaptiveMean;
        this.adaptiveStandardDeviation = adaptiveStandardDeviation;
        this.adaptiveSampleCount = adaptiveSampleCount;
        this.adaptiveUpdatedAt = adaptiveUpdatedAt;
    }

    private void validateBaseline(
            double mean,
            double standardDeviation,
            int sampleCount,
            String name
    ) {

        if (sampleCount < 0) {
            throw new IllegalArgumentException(
                    name + " sample count cannot be negative."
            );
        }

        if (!Double.isFinite(mean)
                || !Double.isFinite(standardDeviation)
                || standardDeviation < 0) {
            throw new IllegalArgumentException(
                    name + " baseline values are invalid."
            );
        }

        if (sampleCount == 0 && (mean != 0 || standardDeviation != 0)) {
            throw new IllegalArgumentException(
                    "Unavailable " + name + " baseline must contain zero values."
            );
        }
    }

    public boolean hasInitialBaseline() {
        return initialSampleCount > 0;
    }

    public boolean hasAdaptiveBaseline() {
        return adaptiveSampleCount > 0;
    }

    public double getInitialMean() {
        return initialMean;
    }

    public double getInitialStandardDeviation() {
        return initialStandardDeviation;
    }

    public int getInitialSampleCount() {
        return initialSampleCount;
    }

    public LocalDateTime getInitialPeriodStart() {
        return initialPeriodStart;
    }

    public LocalDateTime getInitialPeriodEnd() {
        return initialPeriodEnd;
    }

    public double getAdaptiveMean() {
        return adaptiveMean;
    }

    public double getAdaptiveStandardDeviation() {
        return adaptiveStandardDeviation;
    }

    public int getAdaptiveSampleCount() {
        return adaptiveSampleCount;
    }

    public LocalDateTime getAdaptiveUpdatedAt() {
        return adaptiveUpdatedAt;
    }
}