package astra.monitoring;

import astra.analytics.IndicatorProfile;
import astra.analytics.ValueStatus;
import astra.model.Alert;
import astra.model.Measurement;
import astra.model.enums.AlertStatus;
import astra.model.enums.AlertType;
import astra.model.enums.MeasurementType;
import astra.model.enums.Severity;
import astra.repository.AlertRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Checks new measurements and creates alerts when necessary.
 */
public class MonitoringService {

    private final AlertRepository alertRepository;

    public MonitoringService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    public void process(Measurement measurement) throws SQLException {

        IndicatorProfile profile =
                IndicatorProfile.forType(measurement.getType());

        ValueStatus status =
                profile.classify(measurement.getValue());

        if (status == ValueStatus.NORMAL) {
            return;
        }

        AlertType alertType = getAlertType(
                measurement.getType(),
                status
        );

        Severity severity;

        if (status == ValueStatus.CRITICAL_LOW
                || status == ValueStatus.CRITICAL_HIGH) {

            severity = Severity.CRITICAL;

        } else {

            severity = Severity.MEDIUM;
        }

        List<Alert> existingAlerts =
                alertRepository.findByCrewMemberId(
                        measurement.getCrewMemberId()
                );

        int highestSeverity = 0;

        for (Alert alert : existingAlerts) {

            boolean sameMeasurement =
                    alert.getMeasurementType() == measurement.getType();

            boolean sameAlertType =
                    alert.getType() == alertType;

            boolean unresolved =
                    alert.getStatus() != AlertStatus.RESOLVED;

            if (sameMeasurement && sameAlertType && unresolved) {

                int currentSeverity = alert.getSeverity().getLevel();

                if (currentSeverity > highestSeverity) {
                    highestSeverity = currentSeverity;
                }
            }
        }

        if (highestSeverity >= severity.getLevel()) {
            return;
        }

        String message = measurement.getType()
                + " is outside the normal demonstration range. "
                + "Value: " + measurement.getValue()
                + " " + measurement.getType().getUnit();

        Alert alert = new Alert(
                measurement.getCrewMemberId(),
                measurement.getId(),
                measurement.getType(),
                alertType,
                severity,
                message,
                LocalDateTime.now()
        );

        alertRepository.save(alert);
    }

    private AlertType getAlertType(
            MeasurementType type,
            ValueStatus status
    ) {

        boolean low =
                status == ValueStatus.WARNING_LOW
                        || status == ValueStatus.CRITICAL_LOW;

        switch (type) {

            case HEART_RATE:
                if (low) {
                    return AlertType.LOW_HEART_RATE;
                }
                return AlertType.HIGH_HEART_RATE;

            case SPO2:
                return AlertType.LOW_SPO2;

            case SYSTOLIC_BP:
            case DIASTOLIC_BP:
                if (low) {
                    return AlertType.LOW_BLOOD_PRESSURE;
                }
                return AlertType.HIGH_BLOOD_PRESSURE;

            case BLOOD_GLUCOSE:
                if (low) {
                    return AlertType.LOW_BLOOD_GLUCOSE;
                }
                return AlertType.HIGH_BLOOD_GLUCOSE;

            case BODY_TEMPERATURE:
                if (low) {
                    return AlertType.LOW_BODY_TEMPERATURE;
                }
                return AlertType.HIGH_BODY_TEMPERATURE;

            case SLEEP_DURATION:
                return AlertType.ABNORMAL_SLEEP_DURATION;

            default:
                throw new IllegalArgumentException(
                        "Unknown measurement type"
                );
        }
    }
}