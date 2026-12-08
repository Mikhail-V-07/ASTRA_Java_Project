package astra.analytics.result;

import astra.analytics.enums.TrendDirection;

/**
 * Stores time-series trend analysis results.
 */
public final class TrendResult {

    private final TrendDirection direction;
    private final double movingAverage;
    private final double rateOfChangePerHour;
    private final double regressionSlopePerHour;
    private final int sampleCount;
    private final int movingAverageWindow;

    public TrendResult(
            TrendDirection direction,
            double movingAverage,
            double rateOfChangePerHour,
            double regressionSlopePerHour,
            int sampleCount,
            int movingAverageWindow
    ) {

        if (direction == null) {
            throw new IllegalArgumentException(
                    "Trend direction cannot be null."
            );
        }

        if (sampleCount < 0 || movingAverageWindow < 1) {
            throw new IllegalArgumentException(
                    "Invalid trend sample count or window."
            );
        }

        if (direction == TrendDirection.INSUFFICIENT_DATA) {

            if (sampleCount >= 2) {
                throw new IllegalArgumentException(
                        "Trend marked insufficient despite having enough samples."
                );
            }

        } else {

            if (sampleCount < 2) {
                throw new IllegalArgumentException(
                        "At least two samples are required for a trend."
                );
            }

            if (!Double.isFinite(movingAverage)
                    || !Double.isFinite(rateOfChangePerHour)
                    || !Double.isFinite(regressionSlopePerHour)) {
                throw new IllegalArgumentException(
                        "Trend values must be finite."
                );
            }
        }

        this.direction = direction;
        this.movingAverage = movingAverage;
        this.rateOfChangePerHour = rateOfChangePerHour;
        this.regressionSlopePerHour = regressionSlopePerHour;
        this.sampleCount = sampleCount;
        this.movingAverageWindow = movingAverageWindow;
    }

    public TrendDirection getDirection() {
        return direction;
    }

    public double getMovingAverage() {
        return movingAverage;
    }

    public double getRateOfChangePerHour() {
        return rateOfChangePerHour;
    }

    public double getRegressionSlopePerHour() {
        return regressionSlopePerHour;
    }

    public int getSampleCount() {
        return sampleCount;
    }

    public int getMovingAverageWindow() {
        return movingAverageWindow;
    }

    public boolean hasSufficientData() {
        return direction != TrendDirection.INSUFFICIENT_DATA;
    }
}