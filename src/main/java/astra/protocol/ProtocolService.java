package astra.protocol;

import astra.model.Alert;
import astra.model.MedicalProtocol;
import astra.model.enums.AlertType;
import astra.model.enums.MeasurementType;
import astra.model.enums.Severity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

// Stores and provides medical protocols
public class ProtocolService {

    private final List<MedicalProtocol> protocols;
    private final ProtocolMatcher matcher;

    public ProtocolService() {
        matcher = new ProtocolMatcher();
        protocols = createProtocols();
    }

    // Returns all available protocols
    public List<MedicalProtocol> getAllProtocols() {
        return protocols;
    }

    // Finds a protocol by ID
    public Optional<MedicalProtocol> getProtocolById(int id) {
        return protocols.stream()
                .filter(protocol -> protocol.getId() == id)
                .findFirst();
    }

    // Finds protocols matching an alert
    public List<MedicalProtocol> getRecommendedProtocols(Alert alert) {
        return matcher.findMatchingProtocols(alert, protocols);
    }

    // Creates demonstration protocols
    private List<MedicalProtocol> createProtocols() {

        return List.of(

                new MedicalProtocol(
                        1,
                        "High Heart Rate",
                        "Cardiovascular",
                        "Protocol for high heart rate.",
                        AlertType.HIGH_HEART_RATE,
                        Set.of(MeasurementType.HEART_RATE),
                        Severity.MEDIUM,
                        List.of(
                                "Check heart rate again",
                                "Review recent activity",
                                "Inform the medical officer if it continues"
                        ),
                        "This is not a medical diagnosis.",
                        "Monitor heart rate.",
                        "ASTRA Demonstration Protocol"
                ),

                new MedicalProtocol(
                        2,
                        "Low Heart Rate",
                        "Cardiovascular",
                        "Protocol for low heart rate.",
                        AlertType.LOW_HEART_RATE,
                        Set.of(MeasurementType.HEART_RATE),
                        Severity.MEDIUM,
                        List.of(
                                "Check heart rate again",
                                "Monitor the astronaut",
                                "Inform the medical officer"
                        ),
                        "This is not a medical diagnosis.",
                        "Continue monitoring heart rate.",
                        "ASTRA Demonstration Protocol"
                ),

                new MedicalProtocol(
                        3,
                        "Low Oxygen Saturation",
                        "Respiratory",
                        "Protocol for low oxygen saturation.",
                        AlertType.LOW_SPO2,
                        Set.of(MeasurementType.SPO2),
                        Severity.HIGH,
                        List.of(
                                "Check SpO2 again",
                                "Check sensor placement",
                                "Inform the medical officer"
                        ),
                        "The sensor may give an incorrect reading.",
                        "Monitor oxygen saturation.",
                        "ASTRA Demonstration Protocol"
                ),

                new MedicalProtocol(
                        4,
                        "High Blood Pressure",
                        "Cardiovascular",
                        "Protocol for high blood pressure.",
                        AlertType.HIGH_BLOOD_PRESSURE,
                        Set.of(
                                MeasurementType.SYSTOLIC_BP,
                                MeasurementType.DIASTOLIC_BP
                        ),
                        Severity.MEDIUM,
                        List.of(
                                "Measure blood pressure again",
                                "Review recent activity",
                                "Inform the medical officer"
                        ),
                        "One measurement is not enough for a diagnosis.",
                        "Monitor blood pressure.",
                        "ASTRA Demonstration Protocol"
                ),

                new MedicalProtocol(
                        5,
                        "Low Blood Glucose",
                        "Metabolic",
                        "Protocol for low blood glucose.",
                        AlertType.LOW_BLOOD_GLUCOSE,
                        Set.of(MeasurementType.BLOOD_GLUCOSE),
                        Severity.HIGH,
                        List.of(
                                "Check glucose level again",
                                "Inform the medical officer",
                                "Follow medical instructions"
                        ),
                        "This is not a medical diagnosis.",
                        "Check glucose level again as instructed.",
                        "ASTRA Demonstration Protocol"
                ),

                new MedicalProtocol(
                        6,
                        "High Blood Glucose",
                        "Metabolic",
                        "Protocol for high blood glucose.",
                        AlertType.HIGH_BLOOD_GLUCOSE,
                        Set.of(MeasurementType.BLOOD_GLUCOSE),
                        Severity.MEDIUM,
                        List.of(
                                "Repeat the measurement",
                                "Review recent food intake",
                                "Inform the medical officer"
                        ),
                        "One measurement is not enough for a diagnosis.",
                        "Monitor glucose level.",
                        "ASTRA Demonstration Protocol"
                ),

                new MedicalProtocol(
                        7,
                        "High Body Temperature",
                        "Thermal Monitoring",
                        "Protocol for high body temperature.",
                        AlertType.HIGH_BODY_TEMPERATURE,
                        Set.of(MeasurementType.BODY_TEMPERATURE),
                        Severity.MEDIUM,
                        List.of(
                                "Check temperature again",
                                "Check the sensor",
                                "Inform the medical officer"
                        ),
                        "The sensor may give an incorrect reading.",
                        "Monitor temperature and symptoms.",
                        "ASTRA Demonstration Protocol"
                ),

                new MedicalProtocol(
                        8,
                        "Abnormal Sleep Duration",
                        "Sleep Monitoring",
                        "Protocol for abnormal sleep duration.",
                        AlertType.ABNORMAL_SLEEP_DURATION,
                        Set.of(MeasurementType.SLEEP_DURATION),
                        Severity.LOW,
                        List.of(
                                "Review the sleep record",
                                "Check the astronaut's schedule",
                                "Monitor sleep patterns"
                        ),
                        "Sleep duration alone does not show a health problem.",
                        "Continue tracking sleep.",
                        "ASTRA Demonstration Protocol"
                ),

                new MedicalProtocol(
                        9,
                        "Low Blood Pressure",
                        "Cardiovascular",
                        "Protocol for low blood pressure.",
                        AlertType.LOW_BLOOD_PRESSURE,
                        Set.of(
                                MeasurementType.SYSTOLIC_BP,
                                MeasurementType.DIASTOLIC_BP
                        ),
                        Severity.MEDIUM,
                        List.of(
                                "Repeat the blood pressure measurement",
                                "Check both systolic and diastolic values",
                                "Inform the medical officer"
                        ),
                        "A single reading does not establish a diagnosis.",
                        "Continue monitoring blood pressure.",
                        "ASTRA Demonstration Protocol"
                ),

                new MedicalProtocol(
                        10,
                        "Low Body Temperature",
                        "Thermal Monitoring",
                        "Protocol for low body temperature.",
                        AlertType.LOW_BODY_TEMPERATURE,
                        Set.of(MeasurementType.BODY_TEMPERATURE),
                        Severity.MEDIUM,
                        List.of(
                                "Repeat the temperature measurement",
                                "Check the sensor placement",
                                "Inform the medical officer"
                        ),
                        "The sensor may give an incorrect reading.",
                        "Continue monitoring body temperature.",
                        "ASTRA Demonstration Protocol"
                )
        );
    }
}
