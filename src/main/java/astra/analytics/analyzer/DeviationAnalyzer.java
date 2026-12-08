package astra.analytics.analyzer;

import astra.analytics.AnalysisConfiguration;
import astra.analytics.model.TimeSeries;
import astra.analytics.result.BaselineResult;
import astra.analytics.result.DeviationResult;
import astra.analytics.analyzer.TimeSeriesAnalyzer;

public class DeviationAnalyzer implements TimeSeriesAnalyzer<DeviationResult> {

    private final BaselineCalculator baselineCalculator;
    private final AnalysisConfiguration configuration;

    public DeviationAnalyzer(AnalysisConfiguration configuration) {
        this.configuration = configuration;
        this.baselineCalculator = new BaselineCalculator(configuration);
    }

    @Override
    public DeviationResult analyze(TimeSeries timeSeries) {
        BaselineResult baseline = baselineCalculator.analyze(timeSeries);
        return analyze(timeSeries, baseline);
    }

    public DeviationResult analyze(TimeSeries timeSeries, BaselineResult baseline) {

        if (timeSeries.isEmpty()) {
            return new DeviationResult(
                    0, 0, 0, 0, Double.NaN, false
            );
        }

        double currentValue = timeSeries.getMeasurements()
                .get(timeSeries.getSampleCount() - 1)
                .getValue();

        double referenceValue;
        double standardDeviation;

        if (baseline.hasAdaptiveBaseline()) {
            referenceValue = baseline.getAdaptiveMean();
            standardDeviation = baseline.getAdaptiveStandardDeviation();
        } else if (baseline.hasInitialBaseline()) {
            referenceValue = baseline.getInitialMean();
            standardDeviation = baseline.getInitialStandardDeviation();
        } else {
            return new DeviationResult(
                    currentValue,
                    currentValue,
                    0,
                    0,
                    Double.NaN,
                    false
            );
        }

        double difference = currentValue - referenceValue;
        double absoluteDeviation = Math.abs(difference);

        double percentageDeviation = referenceValue == 0
                ? Double.NaN
                : difference / Math.abs(referenceValue) * 100.0;

        boolean hasZScore = standardDeviation > 0;
        double zScore = hasZScore
                ? difference / standardDeviation
                : Double.NaN;

        if (standardDeviation == 0 && currentValue == referenceValue) {
            hasZScore = true;
            zScore = 0;
        }

        return new DeviationResult(
                currentValue,
                referenceValue,
                absoluteDeviation,
                percentageDeviation,
                zScore,
                hasZScore
        );
    }
}
