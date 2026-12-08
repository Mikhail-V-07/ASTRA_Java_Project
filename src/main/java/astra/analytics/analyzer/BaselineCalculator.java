package astra.analytics.analyzer;

import astra.analytics.AnalysisConfiguration;
import astra.analytics.result.BaselineResult;
import astra.analytics.model.TimeSeries;
import astra.model.Measurement;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Calculates initial and adaptive baselines.
 */
public class BaselineCalculator
        implements TimeSeriesAnalyzer<BaselineResult> {

    private final AnalysisConfiguration configuration;

    public BaselineCalculator(AnalysisConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public BaselineResult analyze(TimeSeries timeSeries) {

        LocalDateTime initialStart = timeSeries.getStart();
        LocalDateTime initialEnd = initialStart.plus(
                configuration.getInitialBaselinePeriod()
        );
        if (initialEnd.isAfter(timeSeries.getEnd())) {
            initialEnd = timeSeries.getEnd();
        }

        List<Measurement> initialMeasurements = new ArrayList<>();

        for (Measurement measurement : timeSeries.getMeasurements()) {

            LocalDateTime timestamp = measurement.getTimestamp();

            if (!timestamp.isBefore(initialStart)
                    && timestamp.isBefore(initialEnd)) {
                initialMeasurements.add(measurement);
            }
        }

        LocalDateTime adaptiveStart = timeSeries.getEnd().minus(
                configuration.getAdaptiveBaselineWindow()
        );

        if (adaptiveStart.isBefore(timeSeries.getStart())) {
            adaptiveStart = timeSeries.getStart();
        }

        List<Measurement> adaptiveMeasurements = new ArrayList<>();

        for (Measurement measurement : timeSeries.getMeasurements()) {

            LocalDateTime timestamp = measurement.getTimestamp();

            if (!timestamp.isBefore(adaptiveStart)
                    && timestamp.isBefore(timeSeries.getEnd())) {
                adaptiveMeasurements.add(measurement);
            }
        }

        // Calculate the initial baseline first.
        double[] initialStats = calculateStats(initialMeasurements);

// Create a temporary result to use the initial baseline for filtering.
        BaselineResult initialBaseline = new BaselineResult(
                initialStats[0],
                initialStats[1],
                initialMeasurements.size(),
                initialMeasurements.isEmpty() ? null : initialStart,
                initialMeasurements.isEmpty() ? null : initialEnd,

                0,
                0,
                0,
                null
        );

// Remove abnormal measurements from the adaptive baseline.
        List<Measurement> filteredAdaptiveMeasurements =
                filterAdaptiveMeasurements(adaptiveMeasurements, initialBaseline);

// Calculate adaptive baseline using filtered measurements.
        double[] adaptiveStats = calculateStats(filteredAdaptiveMeasurements);

        LocalDateTime initialPeriodStart =
                initialMeasurements.isEmpty() ? null : initialStart;

        LocalDateTime initialPeriodEnd =
                initialMeasurements.isEmpty() ? null : initialEnd;

        LocalDateTime adaptiveUpdatedAt = null;

        if (!filteredAdaptiveMeasurements.isEmpty()) {
            adaptiveUpdatedAt = filteredAdaptiveMeasurements
                    .get(filteredAdaptiveMeasurements.size() - 1)
                    .getTimestamp();
        }

        return new BaselineResult(
                initialStats[0],
                initialStats[1],
                initialMeasurements.size(),
                initialPeriodStart,
                initialPeriodEnd,

                adaptiveStats[0],
                adaptiveStats[1],
                adaptiveMeasurements.size(),
                adaptiveUpdatedAt
        );
    }

    private double[] calculateStats(List<Measurement> measurements) {

        if (measurements.isEmpty()) {
            return new double[]{0, 0};
        }

        double sum = 0;

        for (Measurement measurement : measurements) {
            sum += measurement.getValue();
        }

        double mean = sum / measurements.size();

        double squaredDifferences = 0;

        for (Measurement measurement : measurements) {
            squaredDifferences += Math.pow(
                    measurement.getValue() - mean, 2
            );
        }

        double standardDeviation = Math.sqrt(
                squaredDifferences / measurements.size()
        );

        return new double[]{mean, standardDeviation};
    }

    private List<Measurement> filterAdaptiveMeasurements(
            List<Measurement> adaptiveMeasurements,
            BaselineResult initialBaseline
    ) {
        if (adaptiveMeasurements.isEmpty()) {
            return List.of();
        }

        if (!initialBaseline.hasInitialBaseline()) {
            return adaptiveMeasurements;
        }

        double mean = initialBaseline.getInitialMean();
        double standardDeviation = initialBaseline.getInitialStandardDeviation();

        double lowerBound;
        double upperBound;

        if (standardDeviation > 0) {
            double allowedDeviation =
                    configuration.getZScoreThreshold() * standardDeviation;

            lowerBound = mean - allowedDeviation;
            upperBound = mean + allowedDeviation;
        } else {
            double tolerance = Math.max(Math.abs(mean) * 0.01, 0.000001);

            lowerBound = mean - tolerance;
            upperBound = mean + tolerance;
        }

        return adaptiveMeasurements.stream()
                .filter(measurement ->
                        measurement.getValue() >= lowerBound
                                && measurement.getValue() <= upperBound)
                .toList();
    }
}
