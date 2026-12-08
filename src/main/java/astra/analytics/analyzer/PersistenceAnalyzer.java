package astra.analytics.analyzer;

import astra.analytics.AnalysisConfiguration;
import astra.analytics.model.TimeSeries;
import astra.analytics.result.BaselineResult;
import astra.analytics.result.PersistenceResult;
import astra.model.Measurement;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class PersistenceAnalyzer implements TimeSeriesAnalyzer<PersistenceResult> {

    private final BaselineCalculator baselineCalculator;
    private final AnalysisConfiguration configuration;

    public PersistenceAnalyzer(AnalysisConfiguration configuration) {
        this.configuration = configuration;
        this.baselineCalculator = new BaselineCalculator(configuration);
    }

    @Override
    public PersistenceResult analyze(TimeSeries timeSeries) {
        BaselineResult baseline = baselineCalculator.analyze(timeSeries);
        return analyze(timeSeries, baseline);
    }

    public PersistenceResult analyze(TimeSeries timeSeries, BaselineResult baseline) {

        List<Measurement> measurements = timeSeries.getMeasurements();

        if (measurements.isEmpty()
                || (!baseline.hasAdaptiveBaseline() && !baseline.hasInitialBaseline())) {

            return new PersistenceResult(
                    0, 0, 0, Duration.ZERO,
                    null, null, false, false
            );
        }

        double referenceValue;
        double standardDeviation;

        if (baseline.hasAdaptiveBaseline()) {
            referenceValue = baseline.getAdaptiveMean();
            standardDeviation = baseline.getAdaptiveStandardDeviation();
        } else {
            referenceValue = baseline.getInitialMean();
            standardDeviation = baseline.getInitialStandardDeviation();
        }

        double threshold = standardDeviation > 0
                ? configuration.getZScoreThreshold() * standardDeviation
                : 0.000001;

        int currentStreak = 0;
        int longestStreak = 0;
        int episodes = 0;

        LocalDateTime currentEpisodeStart = null;
        LocalDateTime lastDeviationAt = null;
        LocalDateTime currentEpisodeEnd = null;
        LocalDateTime recoveryAt = null;

        boolean previousWasDeviation = false;

        for (Measurement measurement : measurements) {

            boolean deviating = Math.abs(
                    measurement.getValue() - referenceValue
            ) > threshold;

            if (deviating) {

                if (!previousWasDeviation) {
                    episodes++;
                    currentEpisodeStart = measurement.getTimestamp();
                }

                currentStreak++;
                longestStreak = Math.max(longestStreak, currentStreak);

                lastDeviationAt = measurement.getTimestamp();
                currentEpisodeEnd = measurement.getTimestamp();

            } else {

                if (previousWasDeviation) {
                    recoveryAt = measurement.getTimestamp();
                }

                currentStreak = 0;
                currentEpisodeStart = null;
                currentEpisodeEnd = null;
            }

            previousWasDeviation = deviating;
        }

        boolean currentlyDeviating = previousWasDeviation;
        boolean recovered = !currentlyDeviating && recoveryAt != null;

        Duration currentDuration = Duration.ZERO;

        if (currentlyDeviating && currentEpisodeStart != null) {
            currentDuration = Duration.between(
                    currentEpisodeStart,
                    currentEpisodeEnd
            );
        }

        return new PersistenceResult(
                currentStreak,
                longestStreak,
                episodes,
                currentDuration,
                lastDeviationAt,
                recovered ? recoveryAt : null,
                currentlyDeviating,
                recovered
        );
    }
}
