package astra.analytics.result;

import astra.model.enums.MeasurementType;

import java.time.LocalDateTime;

/**
 * Combines all analysis results for one measurement type
 * belonging to one crew member.
 */

public final class AnalyticsResult {

    private final int crewMemberId;
    private final MeasurementType measurementType;

    private final LocalDateTime periodStart;
    private final LocalDateTime periodEnd;
    private final LocalDateTime analyzedAt;

    private final StatisticsResult statistics;
    private final BaselineResult baseline;
    private final TrendResult trend;
    private final DeviationResult deviation;
    private final PersistenceResult persistence;
    private final DataQualityResult dataQuality;

    public AnalyticsResult(
            int crewMemberId,
            MeasurementType measurementType,
            LocalDateTime periodStart,
            LocalDateTime periodEnd,
            LocalDateTime analyzedAt,
            StatisticsResult statistics,
            BaselineResult baseline,
            TrendResult trend,
            DeviationResult deviation,
            PersistenceResult persistence,
            DataQualityResult dataQuality
    ) {

        if (crewMemberId <= 0) {
            throw new IllegalArgumentException(
                    "Crew member ID must be positive."
            );
        }

        if (measurementType == null) {
            throw new IllegalArgumentException(
                    "Measurement type cannot be null."
            );
        }

        if (periodStart == null || periodEnd == null
                || !periodStart.isBefore(periodEnd)) {
            throw new IllegalArgumentException(
                    "Analysis period is invalid."
            );
        }

        if (analyzedAt == null) {
            throw new IllegalArgumentException(
                    "Analysis timestamp cannot be null."
            );
        }

        if (statistics == null || baseline == null
                || trend == null || deviation == null
                || persistence == null || dataQuality == null) {
            throw new IllegalArgumentException(
                    "All analysis results must be provided."
            );
        }

        this.crewMemberId = crewMemberId;
        this.measurementType = measurementType;

        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.analyzedAt = analyzedAt;

        this.statistics = statistics;
        this.baseline = baseline;
        this.trend = trend;
        this.deviation = deviation;
        this.persistence = persistence;
        this.dataQuality = dataQuality;
    }

    public int getCrewMemberId() {
        return crewMemberId;
    }

    public MeasurementType getMeasurementType() {
        return measurementType;
    }

    public LocalDateTime getPeriodStart() {
        return periodStart;
    }

    public LocalDateTime getPeriodEnd() {
        return periodEnd;
    }

    public LocalDateTime getAnalyzedAt() {
        return analyzedAt;
    }

    public StatisticsResult getStatistics() {
        return statistics;
    }

    public BaselineResult getBaseline() {
        return baseline;
    }

    public TrendResult getTrend() {
        return trend;
    }

    public DeviationResult getDeviation() {
        return deviation;
    }

    public PersistenceResult getPersistence() {
        return persistence;
    }

    public DataQualityResult getDataQuality() {
        return dataQuality;
    }
}