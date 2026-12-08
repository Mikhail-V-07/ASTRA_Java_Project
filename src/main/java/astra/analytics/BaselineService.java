package astra.analytics;

import astra.analytics.analyzer.BaselineCalculator;
import astra.analytics.enums.BaselineType;
import astra.analytics.model.TimeSeries;
import astra.analytics.model.BaselineSnapshot;
import astra.analytics.result.BaselineResult;
import astra.model.enums.MeasurementType;
import astra.repository.BaselineRepository;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class BaselineService {

    private final BaselineCalculator calculator;
    private final BaselineRepository repository;
    private final Duration updateInterval;
    private final AnalysisConfiguration configuration;

    public BaselineService(
            BaselineCalculator calculator,
            BaselineRepository repository,
            Duration updateInterval,
            AnalysisConfiguration configuration
    ) {
        if (calculator == null || repository == null || updateInterval == null
                || updateInterval.isNegative() || updateInterval.isZero()) {
            throw new IllegalArgumentException("Invalid baseline service configuration.");
        }

        this.calculator = calculator;
        this.repository = repository;
        this.updateInterval = updateInterval;
        this.configuration = configuration;
    }

    public BaselineResult calculateAndSave(TimeSeries timeSeries) throws SQLException {

        BaselineResult result = calculator.analyze(timeSeries);

        LocalDateTime now = LocalDateTime.now();

        if (result.hasInitialBaseline()) {
            saveIfNeeded(
                    timeSeries,
                    BaselineType.INITIAL,
                    result.getInitialMean(),
                    result.getInitialStandardDeviation(),
                    result.getInitialSampleCount(),
                    result.getInitialPeriodStart(),
                    result.getInitialPeriodEnd(),
                    now,
                    false
            );
        }

        if (result.hasAdaptiveBaseline()) {
            saveIfNeeded(
                    timeSeries,
                    BaselineType.ADAPTIVE,
                    result.getAdaptiveMean(),
                    result.getAdaptiveStandardDeviation(),
                    result.getAdaptiveSampleCount(),
                    getAdaptivePeriodStart(timeSeries),
                    result.getAdaptiveUpdatedAt(),
                    now,
                    true
            );
        }

        return result;
    }

    private LocalDateTime getAdaptivePeriodStart(TimeSeries timeSeries) {
        LocalDateTime adaptiveStart = timeSeries.getEnd()
                .minus(configuration.getAdaptiveBaselineWindow());

        return adaptiveStart.isBefore(timeSeries.getStart())
                ? timeSeries.getStart()
                : adaptiveStart;
    }

    private void saveIfNeeded(
            TimeSeries timeSeries,
            BaselineType baselineType,
            double mean,
            double standardDeviation,
            int sampleCount,
            LocalDateTime periodStart,
            LocalDateTime periodEnd,
            LocalDateTime now,
            boolean checkUpdateInterval
    ) throws SQLException {

        if (sampleCount <= 0 || periodStart == null || periodEnd == null) {
            return;
        }

        Optional<BaselineSnapshot> latest = repository.findLatest(
                timeSeries.getCrewMemberId(),
                timeSeries.getMeasurementType(),
                baselineType
        );

        if (latest.isPresent()) {
            BaselineSnapshot previous = latest.get();

            if (checkUpdateInterval
                    && Duration.between(previous.getCreatedAt(), now).compareTo(updateInterval) < 0) {
                return;
            }

            if (sameStatistics(previous, mean, standardDeviation, sampleCount)
                    && previous.getPeriodEnd().equals(periodEnd)) {
                return;
            }
        }

        BaselineSnapshot snapshot = new BaselineSnapshot(
                timeSeries.getCrewMemberId(),
                timeSeries.getMeasurementType(),
                baselineType,
                mean,
                standardDeviation,
                sampleCount,
                periodStart,
                periodEnd,
                now
        );

        repository.save(snapshot);
    }

    private boolean sameStatistics(
            BaselineSnapshot previous,
            double mean,
            double standardDeviation,
            int sampleCount
    ) {
        double epsilon = 0.000001;

        return Math.abs(previous.getMean() - mean) < epsilon
                && Math.abs(previous.getStandardDeviation() - standardDeviation) < epsilon
                && previous.getSampleCount() == sampleCount;
    }

    public List<BaselineSnapshot> getHistory(
            int crewMemberId,
            MeasurementType measurementType
    ) throws SQLException {
        return repository.findByCrewMemberAndType(crewMemberId, measurementType);
    }

    public Optional<BaselineSnapshot> getLatest(
            int crewMemberId,
            MeasurementType measurementType,
            BaselineType baselineType
    ) throws SQLException {
        return repository.findLatest(crewMemberId, measurementType, baselineType);
    }
}