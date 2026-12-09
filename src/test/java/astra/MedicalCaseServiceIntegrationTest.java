package astra;

import astra.database.DatabaseManager;
import astra.model.Alert;
import astra.model.CaseNote;
import astra.model.CrewMember;
import astra.model.MedicalCase;
import astra.model.Measurement;
import astra.model.enums.CaseStatus;
import astra.model.enums.DataOrigin;
import astra.model.enums.MeasurementType;
import astra.monitoring.MeasurementService;
import astra.monitoring.MonitoringService;
import astra.repository.AlertRepository;
import astra.repository.CaseNoteRepository;
import astra.repository.CrewMemberRepository;
import astra.repository.MeasurementRepository;
import astra.repository.MedicalCaseRepository;
import astra.service.MedicalCaseService;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MedicalCaseServiceIntegrationTest {

    private final CrewMemberRepository crewRepository =
            new CrewMemberRepository();

    private final MeasurementRepository measurementRepository =
            new MeasurementRepository();

    private final AlertRepository alertRepository =
            new AlertRepository();

    private final MedicalCaseRepository caseRepository =
            new MedicalCaseRepository();

    private final CaseNoteRepository noteRepository =
            new CaseNoteRepository();

    /**
     * Tests the complete workflow:
     * Measurement -> Alert -> MedicalCase -> CaseNote -> Closed.
     */
    @Test
    void shouldCompleteMedicalCaseWorkflow() throws Exception {

        int crewId = 0;

        try {

            // 1. Create a crew member.

            CrewMember member = new CrewMember(
                    "Medical Workflow Test",
                    30,
                    'M',
                    180.0,
                    80.0,
                    "Test Pilot"
            );

            CrewMember savedMember =
                    crewRepository.save(member);

            crewId = savedMember.getId();

            // 2. Create the monitoring services.

            MonitoringService monitoringService =
                    new MonitoringService(alertRepository);

            MeasurementService measurementService =
                    new MeasurementService(
                            measurementRepository,
                            monitoringService
                    );

            // 3. Record an abnormal measurement.

            Measurement measurement = new Measurement(
                    crewId,
                    MeasurementType.HEART_RATE,
                    120.0,
                    LocalDateTime.now(),
                    DataOrigin.MANUAL
            );

            Measurement savedMeasurement =
                    measurementService.record(measurement);

            assertTrue(savedMeasurement.getId() > 0);

            // 4. Check that an alert was created automatically.

            List<Alert> alerts =
                    alertRepository.findByCrewMemberId(crewId);

            assertEquals(1, alerts.size());

            Alert alert = alerts.get(0);

            assertEquals(
                    MeasurementType.HEART_RATE,
                    alert.getMeasurementType()
            );

            // 5. Create the MedicalCaseService.

            MedicalCaseService caseService =
                    new MedicalCaseService(
                            alertRepository,
                            caseRepository,
                            noteRepository
                    );

            // 6. Create a medical case from the alert.

            MedicalCase medicalCase =
                    caseService.createCase(alert.getId());

            assertTrue(medicalCase.getId() > 0);

            assertEquals(
                    CaseStatus.OPEN,
                    medicalCase.getStatus()
            );

            // 7. Check that a second case cannot be created.

            assertThrows(
                    IllegalStateException.class,
                    () -> caseService.createCase(alert.getId())
            );

            // 8. Start working on the case.

            caseService.startCase(medicalCase.getId());

            MedicalCase inProgressCase =
                    caseRepository.findById(medicalCase.getId())
                            .orElseThrow();

            assertEquals(
                    CaseStatus.IN_PROGRESS,
                    inProgressCase.getStatus()
            );

            // 9. Add a note.

            CaseNote savedNote = caseService.addNote(
                    medicalCase.getId(),
                    "Medical officer reviewed the measurement."
            );

            assertTrue(savedNote.getId() > 0);

            // 10. Read the notes.

            List<CaseNote> notes =
                    caseService.getNotes(medicalCase.getId());

            assertEquals(1, notes.size());

            assertEquals(
                    "Medical officer reviewed the measurement.",
                    notes.get(0).getNote()
            );

            // 11. Close the medical case.

            caseService.closeCase(medicalCase.getId());

            MedicalCase closedCase =
                    caseRepository.findById(medicalCase.getId())
                            .orElseThrow();

            assertEquals(
                    CaseStatus.CLOSED,
                    closedCase.getStatus()
            );

            assertNotNull(closedCase.getClosedAt());

            // 12. A closed case cannot receive new notes.

            assertThrows(
                    IllegalStateException.class,
                    () -> caseService.addNote(
                            medicalCase.getId(),
                            "This note must not be saved."
                    )
            );

            // 13. A closed case cannot be closed again.

            assertThrows(
                    IllegalStateException.class,
                    () -> caseService.closeCase(medicalCase.getId())
            );

        } finally {

            if (crewId > 0) {
                deleteCrewTestData(crewId);
            }
        }
    }

    /**
     * Checks that low and high glucose alerts
     * are treated as two different alert types.
     */
    @Test
    void shouldCreateSeparateLowAndHighGlucoseAlerts()
            throws Exception {

        int crewId = 0;

        try {

            CrewMember member = new CrewMember(
                    "Glucose Test Astronaut",
                    30,
                    'M',
                    180.0,
                    80.0,
                    "Test Pilot"
            );

            CrewMember savedMember =
                    crewRepository.save(member);

            crewId = savedMember.getId();

            MonitoringService monitoringService =
                    new MonitoringService(alertRepository);

            MeasurementService measurementService =
                    new MeasurementService(
                            measurementRepository,
                            monitoringService
                    );

            // Low glucose measurement.

            Measurement lowGlucose = new Measurement(
                    crewId,
                    MeasurementType.BLOOD_GLUCOSE,
                    50.0,
                    LocalDateTime.now(),
                    DataOrigin.MANUAL
            );

            measurementService.record(lowGlucose);

            // High glucose measurement.

            Measurement highGlucose = new Measurement(
                    crewId,
                    MeasurementType.BLOOD_GLUCOSE,
                    200.0,
                    LocalDateTime.now().plusSeconds(1),
                    DataOrigin.MANUAL
            );

            measurementService.record(highGlucose);

            List<Alert> alerts =
                    alertRepository.findByCrewMemberId(crewId);

            assertEquals(2, alerts.size());

            boolean hasLowAlert = false;
            boolean hasHighAlert = false;

            for (Alert alert : alerts) {

                if (alert.getType().name().equals(
                        "LOW_BLOOD_GLUCOSE")) {
                    hasLowAlert = true;
                }

                if (alert.getType().name().equals(
                        "HIGH_BLOOD_GLUCOSE")) {
                    hasHighAlert = true;
                }
            }

            assertTrue(hasLowAlert);
            assertTrue(hasHighAlert);

        } finally {

            if (crewId > 0) {
                deleteCrewTestData(crewId);
            }
        }
    }

    /**
     * Deletes all test data belonging to one test crew member.
     */
    private void deleteCrewTestData(int crewId)
            throws SQLException {

        try (Connection connection =
                     DatabaseManager.getConnection()) {

            // Delete notes first.

            String deleteNotes = """
                    DELETE FROM case_notes
                    WHERE medical_case_id IN (
                        SELECT id
                        FROM medical_cases
                        WHERE alert_id IN (
                            SELECT id
                            FROM alerts
                            WHERE measurement_id IN (
                                SELECT id
                                FROM measurements
                                WHERE crew_member_id = ?
                            )
                        )
                    )
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(deleteNotes)) {

                statement.setInt(1, crewId);
                statement.executeUpdate();
            }

            // Delete medical cases.

            String deleteCases = """
                    DELETE FROM medical_cases
                    WHERE alert_id IN (
                        SELECT id
                        FROM alerts
                        WHERE measurement_id IN (
                            SELECT id
                            FROM measurements
                            WHERE crew_member_id = ?
                        )
                    )
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(deleteCases)) {

                statement.setInt(1, crewId);
                statement.executeUpdate();
            }

            // Delete alerts.

            String deleteAlerts = """
                    DELETE FROM alerts
                    WHERE measurement_id IN (
                        SELECT id
                        FROM measurements
                        WHERE crew_member_id = ?
                    )
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(deleteAlerts)) {

                statement.setInt(1, crewId);
                statement.executeUpdate();
            }

            // Delete measurements.

            String deleteMeasurements = """
                    DELETE FROM measurements
                    WHERE crew_member_id = ?
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(deleteMeasurements)) {

                statement.setInt(1, crewId);
                statement.executeUpdate();
            }

            // Delete the crew member.

            String deleteCrew = """
                    DELETE FROM crew_members
                    WHERE id = ?
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(deleteCrew)) {

                statement.setInt(1, crewId);
                statement.executeUpdate();
            }
        }
    }
}
