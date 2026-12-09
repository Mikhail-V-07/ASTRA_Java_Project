package astra.analytics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Contains basic statistical calculations.
 */
public class Statistics {

    public static double calculateMean(List<Double> values) {
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Values cannot be empty");
        }

        double sum = 0;

        for (double value : values) {
            sum += value;
        }

        return sum / values.size();
    }

    public static double calculateMedian(List<Double> values) {
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Values cannot be empty");
        }

        List<Double> sortedValues = new ArrayList<>(values);

        Collections.sort(sortedValues);

        int size = sortedValues.size();

        if (size % 2 == 1) {
            return sortedValues.get(size / 2);
        }

        double first = sortedValues.get(size / 2 - 1);
        double second = sortedValues.get(size / 2);

        return (first + second) / 2;
    }

    public static double calculateMin(List<Double> values) {

        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Values cannot be empty");
        }

        double min = values.get(0);

        for (double value : values) {
            if (value < min) {
                min = value;
            }
        }

        return min;
    }

    public static double calculateMax(List<Double> values) {

        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Values cannot be empty");
        }

        double max = values.get(0);

        for (double value : values) {
            if (value > max) {
                max = value;
            }
        }

        return max;
    }

    public static double calculateStandardDeviation(List<Double> values) {

        if (values == null || values.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two values are required"
            );
        }

        double mean = calculateMean(values);
        double sum = 0;

        for (double value : values) {

            double difference = value - mean;

            sum += difference * difference;
        }

        double variance = sum / values.size();

        return Math.sqrt(variance);
    }

    public static int countAbnormal(
            List<Double> values,
            IndicatorProfile profile
    ) {

        int count = 0;

        for (double value : values) {

            ValueStatus status = profile.classify(value);

            if (status != ValueStatus.NORMAL) {
                count++;
            }
        }

        return count;
    }

    public static TrendDirection calculateTrend(
            List<Double> values,
            double meaningfulChange
    ) {

        if (values == null || values.size() < 10) {
            return TrendDirection.INSUFFICIENT_DATA;
        }

        double previousSum = 0;
        double recentSum = 0;

        int start = values.size() - 10;

        for (int i = start; i < start + 5; i++) {
            previousSum += values.get(i);
        }

        for (int i = start + 5; i < start + 10; i++) {
            recentSum += values.get(i);
        }

        double previousAverage = previousSum / 5;
        double recentAverage = recentSum / 5;

        double difference = recentAverage - previousAverage;

        if (difference > meaningfulChange) {
            return TrendDirection.RISING;
        }

        if (difference < -meaningfulChange) {
            return TrendDirection.FALLING;
        }

        return TrendDirection.STABLE;
    }
}