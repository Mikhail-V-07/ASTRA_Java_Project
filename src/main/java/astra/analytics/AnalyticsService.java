package astra.analytics;

import astra.model.Measurement;
import astra.model.enums.MeasurementType;
import astra.repository.MeasurementRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides historical analytics for crew measurements.
 */
public class AnalyticsService {

    private final MeasurementRepository measurementRepository;

    public AnalyticsService(MeasurementRepository measurementRepository) {
        this.measurementRepository = measurementRepository;
    }

    public IndicatorSummary summarize(
            int crewMemberId,
            MeasurementType type,
            LocalDateTime from,
            LocalDateTime to
    ) throws SQLException {

        List<Measurement> measurements =
                measurementRepository.findByCrewMemberAndTypeBetween(
                        crewMemberId,
                        type,
                        from,
                        to
                );

        List<Double> values = new ArrayList<>();

        for (Measurement measurement : measurements) {
            values.add(measurement.getValue());
        }

        IndicatorProfile profile = IndicatorProfile.forType(type);

        int count = values.size();

        if (count == 0) {

            return new IndicatorSummary(
                    type,
                    0,
                    null,
                    null,
                    null,
                    null,
                    null,
                    0,
                    null,
                    null,
                    TrendDirection.INSUFFICIENT_DATA
            );
        }

        double minimum = Statistics.calculateMin(values);
        double maximum = Statistics.calculateMax(values);
        double mean = Statistics.calculateMean(values);
        double median = Statistics.calculateMedian(values);

        Double standardDeviation = null;

        if (count >= 2) {
            standardDeviation =
                    Statistics.calculateStandardDeviation(values);
        }

        int abnormalCount =
                Statistics.countAbnormal(values, profile);

        double latestValue = values.get(count - 1);

        Double changeFromPrevious = null;

        if (count >= 2) {

            double previousValue = values.get(count - 2);

            changeFromPrevious = latestValue - previousValue;
        }

        TrendDirection trend = Statistics.calculateTrend(
                values,
                profile.getMeaningfulChange()
        );

        return new IndicatorSummary(
                type,
                count,
                minimum,
                maximum,
                mean,
                median,
                standardDeviation,
                abnormalCount,
                latestValue,
                changeFromPrevious,
                trend
        );
    }

    public List<IndicatorSummary> summarizeAll(
            int crewMemberId,
            LocalDateTime from,
            LocalDateTime to
    ) throws SQLException {

        List<IndicatorSummary> summaries = new ArrayList<>();

        for (MeasurementType type : MeasurementType.values()) {

            IndicatorSummary summary = summarize(
                    crewMemberId,
                    type,
                    from,
                    to
            );

            summaries.add(summary);
        }

        return summaries;
    }
}