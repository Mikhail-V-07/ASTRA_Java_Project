package astra.analytics.result;

import astra.model.enums.MeasurementType;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Combines analytics results for multiple measurement types
 * belonging to one crew member.
 */
public final class CrewAnalyticsResult {

    private final int crewMemberId;
    private final LocalDateTime analyzedAt;

    private final Map<MeasurementType, AnalyticsResult> results;

    public CrewAnalyticsResult(
            int crewMemberId,
            LocalDateTime analyzedAt,
            Map<MeasurementType, AnalyticsResult> results
    ) {

        if (crewMemberId <= 0) {
            throw new IllegalArgumentException(
                    "Crew member ID must be positive."
            );
        }

        if (analyzedAt == null) {
            throw new IllegalArgumentException(
                    "Analysis timestamp cannot be null."
            );
        }

        if (results == null) {
            throw new IllegalArgumentException(
                    "Analytics results cannot be null."
            );
        }

        EnumMap<MeasurementType, AnalyticsResult> copy =
                new EnumMap<>(MeasurementType.class);

        for (Map.Entry<MeasurementType, AnalyticsResult> entry
                : results.entrySet()) {

            MeasurementType type = entry.getKey();
            AnalyticsResult result = entry.getValue();

            if (type == null || result == null) {
                throw new IllegalArgumentException(
                        "Measurement type and analytics result cannot be null."
                );
            }

            if (type != result.getMeasurementType()) {
                throw new IllegalArgumentException(
                        "Result measurement type does not match map key."
                );
            }

            if (result.getCrewMemberId() != crewMemberId) {
                throw new IllegalArgumentException(
                        "All results must belong to the same crew member."
                );
            }

            copy.put(type, result);
        }

        this.crewMemberId = crewMemberId;
        this.analyzedAt = analyzedAt;
        this.results = Collections.unmodifiableMap(copy);
    }

    public int getCrewMemberId() {
        return crewMemberId;
    }

    public LocalDateTime getAnalyzedAt() {
        return analyzedAt;
    }

    public Map<MeasurementType, AnalyticsResult> getResults() {
        return results;
    }

    public AnalyticsResult getResult(MeasurementType type) {
        return results.get(type);
    }

    public boolean hasResult(MeasurementType type) {
        return results.containsKey(type);
    }

    public int getAnalyzedMeasurementCount() {
        return results.size();
    }

    public boolean hasAllMeasurementTypes() {
        return results.size() == MeasurementType.values().length;
    }
}