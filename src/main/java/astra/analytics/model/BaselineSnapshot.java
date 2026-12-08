package astra.analytics.model;

import astra.analytics.enums.BaselineType;
import astra.model.enums.MeasurementType;

import java.time.LocalDateTime;
import java.util.Objects;

public class BaselineSnapshot {

    private final int id;
    private final int crewMemberId;
    private final MeasurementType measurementType;
    private final BaselineType baselineType;

    private final double mean;
    private final double standardDeviation;
    private final int sampleCount;

    private final LocalDateTime periodStart;
    private final LocalDateTime periodEnd;
    private final LocalDateTime createdAt;

    public BaselineSnapshot(
            int crewMemberId,
            MeasurementType measurementType,
            BaselineType baselineType,
            double mean,
            double standardDeviation,
            int sampleCount,
            LocalDateTime periodStart,
            LocalDateTime periodEnd,
            LocalDateTime createdAt
    ) {
        this(0, crewMemberId, measurementType, baselineType,
                mean, standardDeviation, sampleCount,
                periodStart, periodEnd, createdAt);
    }

    public BaselineSnapshot(
            int id,
            int crewMemberId,
            MeasurementType measurementType,
            BaselineType baselineType,
            double mean,
            double standardDeviation,
            int sampleCount,
            LocalDateTime periodStart,
            LocalDateTime periodEnd,
            LocalDateTime createdAt
    ) {
        if (id < 0) {
            throw new IllegalArgumentException("ID cannot be negative.");
        }
        if (crewMemberId <= 0) {
            throw new IllegalArgumentException("Crew member ID must be positive.");
        }
        if (measurementType == null || baselineType == null) {
            throw new IllegalArgumentException("Baseline type and measurement type are required.");
        }
        if (!Double.isFinite(mean) || !Double.isFinite(standardDeviation)
                || standardDeviation < 0) {
            throw new IllegalArgumentException("Invalid baseline statistics.");
        }
        if (sampleCount <= 0) {
            throw new IllegalArgumentException("Sample count must be positive.");
        }
        if (periodStart == null || periodEnd == null || createdAt == null
                || !periodStart.isBefore(periodEnd)) {
            throw new IllegalArgumentException("Invalid baseline period.");
        }

        this.id = id;
        this.crewMemberId = crewMemberId;
        this.measurementType = measurementType;
        this.baselineType = baselineType;
        this.mean = mean;
        this.standardDeviation = standardDeviation;
        this.sampleCount = sampleCount;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getCrewMemberId() {
        return crewMemberId;
    }

    public MeasurementType getMeasurementType() {
        return measurementType;
    }

    public BaselineType getBaselineType() {
        return baselineType;
    }

    public double getMean() {
        return mean;
    }

    public double getStandardDeviation() {
        return standardDeviation;
    }

    public int getSampleCount() {
        return sampleCount;
    }

    public LocalDateTime getPeriodStart() {
        return periodStart;
    }

    public LocalDateTime getPeriodEnd() {
        return periodEnd;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public BaselineSnapshot withId(int newId) {
        return new BaselineSnapshot(
                newId, crewMemberId, measurementType, baselineType,
                mean, standardDeviation, sampleCount,
                periodStart, periodEnd, createdAt
        );
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof BaselineSnapshot that)) return false;

        return id == that.id
                && crewMemberId == that.crewMemberId
                && measurementType == that.measurementType
                && baselineType == that.baselineType
                && Double.compare(mean, that.mean) == 0
                && Double.compare(standardDeviation, that.standardDeviation) == 0
                && sampleCount == that.sampleCount
                && Objects.equals(periodStart, that.periodStart)
                && Objects.equals(periodEnd, that.periodEnd)
                && Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                id, crewMemberId, measurementType, baselineType,
                mean, standardDeviation, sampleCount,
                periodStart, periodEnd, createdAt
        );
    }
}