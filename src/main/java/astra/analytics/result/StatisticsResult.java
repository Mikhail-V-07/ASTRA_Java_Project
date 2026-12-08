package astra.analytics.result;

/**
 * Stores descriptive statistical results for a measurement time series.
 *
 * If sampleCount is zero, statistical values are set to zero and
 * must not be interpreted as calculated statistics.
 */

public final class StatisticsResult {

    private final int sampleCount;

    private final double mean;
    private final double median;
    private final double minimum;
    private final double maximum;
    private final double range;
    private final double standardDeviation;

    public StatisticsResult(
            int sampleCount,
            double mean,
            double median,
            double minimum,
            double maximum,
            double range,
            double standardDeviation
    ) {

        if (sampleCount < 0) {
            throw new IllegalArgumentException(
                    "Sample count cannot be negative."
            );
        }

        if (sampleCount == 0) {

            if (mean != 0 || median != 0 || minimum != 0
                    || maximum != 0 || range != 0
                    || standardDeviation != 0) {
                throw new IllegalArgumentException(
                        "Empty statistics must contain zero values."
                );
            }

        } else {

            validateFinite(mean, "Mean");
            validateFinite(median, "Median");
            validateFinite(minimum, "Minimum");
            validateFinite(maximum, "Maximum");
            validateFinite(range, "Range");
            validateFinite(standardDeviation, "Standard deviation");

            if (minimum > maximum) {
                throw new IllegalArgumentException(
                        "Minimum cannot exceed maximum."
                );
            }

            if (range < 0 || standardDeviation < 0) {
                throw new IllegalArgumentException(
                        "Range and standard deviation cannot be negative."
                );
            }
        }

        this.sampleCount = sampleCount;
        this.mean = mean;
        this.median = median;
        this.minimum = minimum;
        this.maximum = maximum;
        this.range = range;
        this.standardDeviation = standardDeviation;
    }

    private void validateFinite(double value, String fieldName) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(
                    fieldName + " must be finite."
            );
        }
    }

    public boolean hasStatistics() {
        return sampleCount > 0;
    }

    public int getSampleCount() {
        return sampleCount;
    }

    public double getMean() {
        return mean;
    }

    public double getMedian() {
        return median;
    }

    public double getMinimum() {
        return minimum;
    }

    public double getMaximum() {
        return maximum;
    }

    public double getRange() {
        return range;
    }

    public double getStandardDeviation() {
        return standardDeviation;
    }
}