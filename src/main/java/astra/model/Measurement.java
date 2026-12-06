package astra.model;

import astra.model.enums.DataOrigin;
import astra.model.enums.MeasurementType;

import java.time.LocalDateTime;
import java.util.Objects;

public class Measurement {
    private final int id;
    private final int crewMemberId;
    private final MeasurementType type;
    private final double value;
    private final LocalDateTime timestamp;
    private final DataOrigin origin;

    // for first initialization
    public Measurement(
            int crewMemberId,
            MeasurementType type,
            double value,
            LocalDateTime timestamp,
            DataOrigin origin
    ) {
        this(0, crewMemberId, type, value, timestamp, origin);
    }

    //for getting values from SQLLite
    public Measurement(
            int id,
            int crewMemberId,
            MeasurementType type,
            double value,
            LocalDateTime timestamp,
            DataOrigin origin
    ) {
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
        if (crewMemberId <= 0) {
            throw new IllegalArgumentException("crewMemberId must be positive");
        }
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("value must be a finite number");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("timestamp must not be null");
        }
        if (origin == null) {
            throw new IllegalArgumentException("origin must not be null");
        }

        this.id = id;
        this.crewMemberId = crewMemberId;
        this.type = type;
        this.value = value;
        this.timestamp = timestamp;
        this.origin = origin;
    }


    // getters
    public int getId() {
        return id;
    }

    public int getCrewMemberId() {
        return crewMemberId;
    }

    public MeasurementType getType() {
        return type;
    }

    public double getValue() {
        return value;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public DataOrigin getOrigin() {
        return origin;
    }

    // we do not create setters, because we do not need to change old values

    // to compare two objects
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Measurement that)) {
            return false;
        }
        return id == that.id
                && crewMemberId == that.crewMemberId
                && Double.compare(value, that.value) == 0
                && type == that.type
                && Objects.equals(timestamp, that.timestamp)
                && origin == that.origin;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, crewMemberId, type, value, timestamp, origin);
    }
}