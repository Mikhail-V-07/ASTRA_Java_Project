package astra.analytics.analyzer;

import astra.analytics.AnalysisConfiguration;
import astra.analytics.enums.TrendDirection;
import astra.analytics.model.TimeSeries;
import astra.analytics.result.TrendResult;
import astra.model.Measurement;

import java.time.Duration;
import java.util.List;

/**
 * Analyzes trends and changes in a measurement time series.
 */
public class TrendAnalyzer
        implements TimeSeriesAnalyzer<TrendResult> {

    private final AnalysisConfiguration configuration;

    public TrendAnalyzer(AnalysisConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public TrendResult analyze(TimeSeries timeSeries) {

        List<Measurement> measurements = timeSeries.getMeasurements();

        int count = measurements.size();
        int window = configuration.getMovingAverageWindow();

        if (count < 2) {
            return new TrendResult(
                    TrendDirection.INSUFFICIENT_DATA,
                    0,
                    0,
                    0,
                    count,
                    window
            );
        }

        // Calculate moving average using the latest measurements.

        int startIndex = Math.max(0, count - window);

        double sum = 0;
        int movingAverageCount = 0;

        for (int i = startIndex; i < count; i++) {
            sum += measurements.get(i).getValue();
            movingAverageCount++;
        }

        double movingAverage = sum / movingAverageCount;

        // Calculate overall rate of change.

        Measurement first = measurements.get(0);
        Measurement last = measurements.get(count - 1);

        double firstValue = first.getValue();
        double lastValue = last.getValue();

        double hours = Duration.between(
                first.getTimestamp(),
                last.getTimestamp()
        ).toMillis() / 3600000.0;

        double rateOfChange = 0;

        if (hours > 0) {
            rateOfChange = (lastValue - firstValue) / hours;
        }

        // Calculate linear regression slope.

        double averageTime = 0;
        double averageValue = 0;

        double[] times = new double[count];

        for (int i = 0; i < count; i++) {

            times[i] = Duration.between(
                    first.getTimestamp(),
                    measurements.get(i).getTimestamp()
            ).toMillis() / 3600000.0;

            averageTime += times[i];
            averageValue += measurements.get(i).getValue();
        }

        averageTime /= count;
        averageValue /= count;

        double numerator = 0;
        double denominator = 0;

        for (int i = 0; i < count; i++) {

            double timeDifference = times[i] - averageTime;
            double valueDifference =
                    measurements.get(i).getValue() - averageValue;

            numerator += timeDifference * valueDifference;
            denominator += timeDifference * timeDifference;
        }

        double regressionSlope = 0;

        if (denominator > 0) {
            regressionSlope = numerator / denominator;
        }

        // Determine trend direction.

        TrendDirection direction;

        if (Math.abs(regressionSlope) < 0.000001) {
            direction = TrendDirection.STABLE;
        } else if (regressionSlope > 0) {
            direction = TrendDirection.INCREASING;
        } else {
            direction = TrendDirection.DECREASING;
        }

        return new TrendResult(
                direction,
                movingAverage,
                rateOfChange,
                regressionSlope,
                count,
                window
        );
    }
}
