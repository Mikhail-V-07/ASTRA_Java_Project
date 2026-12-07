package astra;

import astra.database.DatabaseManager;
import astra.model.Alert;
import astra.model.CrewMember;
import astra.model.Measurement;
import astra.model.enums.AlertStatus;
import astra.model.enums.AlertType;
import astra.model.enums.DataOrigin;
import astra.model.enums.MeasurementType;
import astra.model.enums.Severity;
import astra.repository.AlertRepository;
import astra.repository.CrewMemberRepository;
import astra.repository.MeasurementRepository;
import astra.model.MedicalCase;
import astra.model.CaseNote;
import astra.model.enums.CaseStatus;
import astra.repository.MedicalCaseRepository;
import astra.repository.CaseNoteRepository;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryIntegrationTest {

    @Test
    void shouldSaveAndLoadCompleteMeasurementAndAlertChain()
            throws SQLException {

        CrewMemberRepository crewRepository =
                new CrewMemberRepository();

        MeasurementRepository measurementRepository =
                new MeasurementRepository();

        AlertRepository alertRepository =
                new AlertRepository();

        MedicalCaseRepository caseRepository =
                new MedicalCaseRepository();

        CaseNoteRepository noteRepository =
                new CaseNoteRepository();

        int crewId = 0;
        int measurementId = 0;
        int alertId = 0;
        int caseId = 0;
        int noteId = 0;

        try {

            // 1. Create and save a crew member

            CrewMember newMember = new CrewMember(
                    "Integration Test Astronaut",
                    35,
                    'M',
                    180.0,
                    80.0,
                    "Test Pilot"
            );

            CrewMember savedMember = crewRepository.save(newMember);
            crewId = savedMember.getId();

            assertTrue(crewId > 0);

            Optional<CrewMember> loadedMember =
                    crewRepository.findById(crewId);

            assertTrue(loadedMember.isPresent());
            assertEquals(
                    "Integration Test Astronaut",
                    loadedMember.get().getName()
            );


            // 2. Create and save a measurement

            Measurement newMeasurement = new Measurement(
                    crewId,
                    MeasurementType.HEART_RATE,
                    120.0,
                    LocalDateTime.now(),
                    DataOrigin.MANUAL
            );

            Measurement savedMeasurement =
                    measurementRepository.save(newMeasurement);

            measurementId = savedMeasurement.getId();

            assertTrue(measurementId > 0);
            assertEquals(crewId, savedMeasurement.getCrewMemberId());


            // 3. Load the measurement by its ID

            Optional<Measurement> loadedMeasurement =
                    measurementRepository.findById(measurementId);

            assertTrue(loadedMeasurement.isPresent());
            assertEquals(
                    MeasurementType.HEART_RATE,
                    loadedMeasurement.get().getType()
            );
            assertEquals(
                    120.0,
                    loadedMeasurement.get().getValue()
            );


            // 4. Load the astronaut's measurement history

            List<Measurement> history =
                    measurementRepository.findByCrewMemberId(crewId);

            final int savedMeasurementId = measurementId;

            assertFalse(history.isEmpty());

            assertTrue(
                    history.stream().anyMatch(
                            m -> m.getId() == savedMeasurementId
                    )
            );


            // 5. Create and save an alert

            Alert newAlert = new Alert(
                    crewId,
                    measurementId,
                    MeasurementType.HEART_RATE,
                    AlertType.HIGH_HEART_RATE,
                    Severity.HIGH,
                    "Test alert: elevated heart rate",
                    LocalDateTime.now()
            );

            Alert savedAlert = alertRepository.save(newAlert);
            alertId = savedAlert.getId();

            assertTrue(alertId > 0);


            // 6. Load the alert using JOIN

            Optional<Alert> loadedAlert =
                    alertRepository.findById(alertId);

            assertTrue(loadedAlert.isPresent());

            assertEquals(crewId, loadedAlert.get().getCrewMemberId());
            assertEquals(
                    measurementId,
                    loadedAlert.get().getMeasurementId()
            );
            assertEquals(
                    MeasurementType.HEART_RATE,
                    loadedAlert.get().getMeasurementType()
            );
            assertEquals(
                    AlertType.HIGH_HEART_RATE,
                    loadedAlert.get().getType()
            );
            assertEquals(
                    Severity.HIGH,
                    loadedAlert.get().getSeverity()
            );


            // 7. Update alert status

            boolean updated = alertRepository.updateStatus(
                    alertId,
                    AlertStatus.ACKNOWLEDGED
            );

            assertTrue(updated);

            Optional<Alert> updatedAlert =
                    alertRepository.findById(alertId);

            assertTrue(updatedAlert.isPresent());
            assertEquals(
                    AlertStatus.ACKNOWLEDGED,
                    updatedAlert.get().getStatus()



            );


// 8. Create and save a medical case

            MedicalCase newCase = new MedicalCase(alertId);

            MedicalCase savedCase = caseRepository.save(newCase);
            caseId = savedCase.getId();

            assertTrue(caseId > 0);
            assertEquals(CaseStatus.OPEN, savedCase.getStatus());


// 9. Find the medical case by its alert ID

            Optional<MedicalCase> loadedCase =
                    caseRepository.findByAlertId(alertId);

            assertTrue(loadedCase.isPresent());
            assertEquals(caseId, loadedCase.get().getId());


// 10. Move the medical case to IN_PROGRESS

            boolean caseUpdated = caseRepository.updateStatus(caseId);

            assertTrue(caseUpdated);

            Optional<MedicalCase> inProgressCase =
                    caseRepository.findById(caseId);

            assertTrue(inProgressCase.isPresent());
            assertEquals(
                    CaseStatus.IN_PROGRESS,
                    inProgressCase.get().getStatus()
            );


// 11. Create and save a case note

            CaseNote newNote = new CaseNote(
                    caseId,
                    "Medical officer reviewed the measurement and recorded an observation."
            );

            CaseNote savedNote = noteRepository.save(newNote);
            noteId = savedNote.getId();

            assertTrue(noteId > 0);


// 12. Load the note by its ID

            Optional<CaseNote> loadedNote =
                    noteRepository.findById(noteId);

            assertTrue(loadedNote.isPresent());
            assertEquals(caseId, loadedNote.get().getMedicalCaseId());


// 13. Load all notes belonging to the case

            List<CaseNote> caseNotes =
                    noteRepository.findByMedicalCaseId(caseId);


            final int savedNoteId = noteId;

            assertFalse(caseNotes.isEmpty());

            assertTrue(
                    caseNotes.stream().anyMatch(
                            note -> note.getId() == savedNoteId
                    )
            );


// 14. Close the medical case

            boolean caseClosed = caseRepository.closeCase(caseId);

            assertTrue(caseClosed);

            Optional<MedicalCase> closedCase =
                    caseRepository.findById(caseId);

            assertTrue(closedCase.isPresent());

            assertEquals(
                    CaseStatus.CLOSED,
                    closedCase.get().getStatus()
            );

            assertNotNull(closedCase.get().getClosedAt());


        } finally {

            try (Connection connection =
                         DatabaseManager.getConnection()) {

                // Delete child records before their parent records
                // to preserve foreign key constraints.

                if (caseId > 0) {
                    deleteById(connection, "case_notes", noteId);
                    deleteById(connection, "medical_cases", caseId);
                }

                if (alertId > 0) {
                    deleteById(connection, "alerts", alertId);
                }

                if (measurementId > 0) {
                    deleteById(connection, "measurements", measurementId);
                }

                if (crewId > 0) {
                    deleteById(connection, "crew_members", crewId);
                }
            }
        }
    }


    private void deleteById(
            Connection connection,
            String table,
            int id
    ) throws SQLException {

        // Table name is supplied only by this test,
        // never by external user input.

        String sql = "DELETE FROM " + table + " WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }
}
