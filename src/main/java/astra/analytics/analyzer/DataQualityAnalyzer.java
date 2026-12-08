package astra.analytics.analyzer;

import astra.analytics.AnalysisConfiguration;
import astra.analytics.model.TimeSeries;
import astra.analytics.result.DataQualityResult;
import astra.model.Measurement;
import astra.analytics.enums.DataQualityStatus;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class DataQualityAnalyzer implements TimeSeriesAnalyzer<DataQualityResult> {

    private final AnalysisConfiguration configuration;

    public DataQualityAnalyzer(AnalysisConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public DataQualityResult analyze(TimeSeries timeSeries) {

        List<Measurement> measurements = timeSeries.getMeasurements();

        int sampleCount = measurements.size();
        Duration expectedInterval = configuration.getExpectedInterval(
                timeSeries.getMeasurementType()
        );

        if (sampleCount == 0) {
            return new DataQualityResult(
                    DataQualityStatus.INSUFFICIENT_DATA,
                    0,
                    0,
                    expectedInterval,
                    null,
                    false,
                    false
            );
        }

        LocalDateTime lastMeasurementAt =
                measurements.get(sampleCount - 1).getTimestamp();

        LocalDateTime referenceTime = timeSeries.getEnd();

        long missingIntervals = 0;

        for (int i = 1; i < measurements.size(); i++) {

            LocalDateTime previous = measurements.get(i - 1).getTimestamp();
            LocalDateTime current = measurements.get(i).getTimestamp();

            long actualSeconds = Duration.between(previous, current).getSeconds();
            long expectedSeconds = expectedInterval.getSeconds();

            if (expectedSeconds > 0 && actualSeconds > expectedSeconds) {
                missingIntervals += Math.max(
                        0,
                        actualSeconds / expectedSeconds - 1
                );
            }
        }

        long trailingSeconds = Duration.between(
                lastMeasurementAt,
                referenceTime
        ).getSeconds();

        if (expectedInterval.getSeconds() > 0
                && trailingSeconds > expectedInterval.getSeconds()) {

            missingIntervals += Math.max(
                    0,
                    trailingSeconds / expectedInterval.getSeconds()
            );
        }

        boolean sufficientSamples =
                sampleCount >= configuration.getMinimumSampleCount();

        boolean stale = Duration.between(
                lastMeasurementAt,
                referenceTime
        ).compareTo(expectedInterval.multipliedBy(2)) > 0;

        DataQualityStatus status;

        if (!sufficientSamples) {
            status = DataQualityStatus.INSUFFICIENT_DATA;
        } else if (stale) {
            status = DataQualityStatus.STALE_DATA;
        } else if (missingIntervals > 0) {
            status = DataQualityStatus.MISSING_DATA;
        } else {
            status = DataQualityStatus.GOOD;
        }

        return new DataQualityResult(
                status,
                sampleCount,
                (int) Math.min(missingIntervals, Integer.MAX_VALUE),
                expectedInterval,
                lastMeasurementAt,
                stale,
                sufficientSamples
        );
    }
}
