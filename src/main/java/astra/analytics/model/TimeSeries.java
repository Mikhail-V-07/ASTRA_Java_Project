package astra.analytics.model;

import astra.model.Measurement;
import astra.model.enums.MeasurementType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Represents a chronological time series of one measurement type
 * belonging to a specific crew member.
 *
 * The analysis period uses an inclusive start and exclusive end.
 */
public final class TimeSeries {

    private final int crewMemberId;
    private final MeasurementType measurementType;
    private final List<Measurement> measurements;
    private final LocalDateTime start;
    private final LocalDateTime end;

    public TimeSeries(
            int crewMemberId,
            MeasurementType measurementType,
            List<Measurement> measurements,
            LocalDateTime start,
            LocalDateTime end
    ) {

        // checkers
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

        if (measurements == null) {
            throw new IllegalArgumentException(
                    "Measurements list cannot be null."
            );
        }

        if (start == null || end == null) {
            throw new IllegalArgumentException(
                    "Analysis period boundaries cannot be null."
            );
        }

        if (!start.isBefore(end)) {
            throw new IllegalArgumentException(
                    "Start timestamp must be before end timestamp."
            );
        }

        List<Measurement> copy = new ArrayList<>(measurements);

        for (Measurement measurement : copy) {

            if (measurement.getCrewMemberId() != crewMemberId) {
                throw new IllegalArgumentException(
                        "All measurements must belong to the same crew member."
                );
            }

            if (measurement.getType() != measurementType) {
                throw new IllegalArgumentException(
                        "All measurements must have the same measurement type."
                );
            }

            LocalDateTime timestamp = measurement.getTimestamp();

            if (timestamp.isBefore(start) || !timestamp.isBefore(end)) {
                throw new IllegalArgumentException(
                        "Measurement timestamp is outside the analysis period."
                );
            }
        }

        /**
        * we use special interface from java.util to compare objects
         **/

        copy.sort(
                Comparator.comparing(Measurement::getTimestamp)
                        .thenComparingInt(Measurement::getId)
        );

        this.crewMemberId = crewMemberId;
        this.measurementType = measurementType;
        this.measurements = List.copyOf(copy);
        this.start = start;
        this.end = end;
    }

    // getters
    public int getCrewMemberId() {
        return crewMemberId;
    }

    public MeasurementType getMeasurementType() {
        return measurementType;
    }

    public List<Measurement> getMeasurements() {
        return measurements;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public int getSampleCount() {
        return measurements.size();
    }

    public boolean isEmpty() {
        return measurements.isEmpty();
    }
}
