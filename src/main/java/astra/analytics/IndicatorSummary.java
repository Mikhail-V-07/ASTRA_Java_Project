package astra.analytics;

import astra.model.enums.MeasurementType;

/**
 * Stores analytical results for one measurement type.
 */
public class IndicatorSummary {

    private final MeasurementType type;

    private final int measurementCount;

    private final Double minimum;
    private final Double maximum;
    private final Double mean;
    private final Double median;
    private final Double standardDeviation;

    private final int abnormalCount;

    private final Double latestValue;
    private final Double changeFromPrevious;

    private final TrendDirection trend;

    public IndicatorSummary(
            MeasurementType type,
            int measurementCount,
            Double minimum,
            Double maximum,
            Double mean,
            Double median,
            Double standardDeviation,
            int abnormalCount,
            Double latestValue,
            Double changeFromPrevious,
            TrendDirection trend
    ) {
        this.type = type;
        this.measurementCount = measurementCount;
        this.minimum = minimum;
        this.maximum = maximum;
        this.mean = mean;
        this.median = median;
        this.standardDeviation = standardDeviation;
        this.abnormalCount = abnormalCount;
        this.latestValue = latestValue;
        this.changeFromPrevious = changeFromPrevious;
        this.trend = trend;
    }

    public MeasurementType getType() {
        return type;
    }

    public int getMeasurementCount() {
        return measurementCount;
    }

    public Double getMinimum() {
        return minimum;
    }

    public Double getMaximum() {
        return maximum;
    }

    public Double getMean() {
        return mean;
    }

    public Double getMedian() {
        return median;
    }

    public Double getStandardDeviation() {
        return standardDeviation;
    }

    public int getAbnormalCount() {
        return abnormalCount;
    }

    public Double getLatestValue() {
        return latestValue;
    }

    public Double getChangeFromPrevious() {
        return changeFromPrevious;
    }

    public TrendDirection getTrend() {
        return trend;
    }
}