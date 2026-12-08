package astra.analytics.analyzer;

import astra.analytics.result.StatisticsResult;
import astra.analytics.model.TimeSeries;
import astra.model.Measurement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Calculates descriptive statistics for a time series.
 */
public class StatisticsCalculator
        implements TimeSeriesAnalyzer<StatisticsResult> {

    @Override
    public StatisticsResult analyze(TimeSeries timeSeries) {

        List<Measurement> measurements = timeSeries.getMeasurements();
        int count = measurements.size();

        if (count == 0) {
            return new StatisticsResult(
                    0, 0, 0, 0, 0, 0, 0
            );
        }

        double sum = 0;
        double minimum = Double.MAX_VALUE;
        double maximum = -Double.MAX_VALUE;

        List<Double> values = new ArrayList<>();

        for (Measurement measurement : measurements) {

            double value = measurement.getValue();

            sum += value;
            values.add(value);

            if (value < minimum) {
                minimum = value;
            }

            if (value > maximum) {
                maximum = value;
            }
        }

        double mean = sum / count;

        Collections.sort(values);

        double median;

        if (count % 2 == 0) {
            median = (values.get(count / 2 - 1)
                    + values.get(count / 2)) / 2.0;
        } else {
            median = values.get(count / 2);
        }

        double squaredDifferences = 0;

        for (double value : values) {
            squaredDifferences += Math.pow(value - mean, 2);
        }

        double standardDeviation =
                Math.sqrt(squaredDifferences / count);

        double range = maximum - minimum;

        return new StatisticsResult(
                count,
                mean,
                median,
                minimum,
                maximum,
                range,
                standardDeviation
        );
    }
}
