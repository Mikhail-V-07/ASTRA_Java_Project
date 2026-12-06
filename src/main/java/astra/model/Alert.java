package astra.model;

import astra.model.enums.AlertStatus;
import astra.model.enums.AlertType;
import astra.model.enums.MeasurementType;
import astra.model.enums.Severity;

import java.time.LocalDateTime;
import java.util.Objects;

// we need alert to keep alerts from our analytics
public class Alert {
    private final int id;
    private final int crewMemberId;
    private final int measurementId;
    private final MeasurementType measurementType; // again, yes, but we need it for ProtocolMatcher, so
    // it will not search in database
    private final AlertType type;
    private final Severity severity;
    private final String message;
    private final LocalDateTime timestamp;
    private AlertStatus status; // we can change only status, nothing else

    // the same as in Measurement.java
    public Alert(
            int crewMemberId,
            int measurementId,
            MeasurementType measurementType,
            AlertType type,
            Severity severity,
            String message,
            LocalDateTime timestamp
    ) {
        this(0, crewMemberId, measurementId, measurementType, type, severity, message, timestamp, AlertStatus.ACTIVE);
    }

    public Alert(
            int id,
            int crewMemberId,
            int measurementId,
            MeasurementType measurementType,
            AlertType type,
            Severity severity,
            String message,
            LocalDateTime timestamp,
            AlertStatus status
    ) {
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
        validatePositive(crewMemberId, "crewMemberId");
        validatePositive(measurementId, "measurementId");
        validateRequiredEnums(measurementType, type, severity);
        validateMessage(message);
        if (timestamp == null) {
            throw new IllegalArgumentException("timestamp must not be null");
        }
        validateStatus(status);

        this.id = id;
        this.crewMemberId = crewMemberId;
        this.measurementId = measurementId;
        this.measurementType = measurementType;
        this.type = type;
        this.severity = severity;
        this.message = message.trim();
        this.timestamp = timestamp;
        this.status = status;
    }

    // getters and setter for status
    public int getId() {
        return id;
    }

    public int getCrewMemberId() {
        return crewMemberId;
    }

    public int getMeasurementId() {
        return measurementId;
    }

    public MeasurementType getMeasurementType() {
        return measurementType;
    }

    public AlertType getType() {
        return type;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        validateStatus(status);
        this.status = status;
    }

    //validation functions
    private void validatePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
    }

    private void validateRequiredEnums(MeasurementType measurementType, AlertType type, Severity severity) {
        if (measurementType == null) {
            throw new IllegalArgumentException("measurementType must not be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        if (severity == null) {
            throw new IllegalArgumentException("severity must not be null");
        }
    }

    private void validateMessage(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message must not be null or blank");
        }
    }

    private void validateStatus(AlertStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("status must not be null");
        }
    }
}