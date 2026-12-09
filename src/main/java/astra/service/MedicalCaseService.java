package astra.service;

import astra.model.Alert;
import astra.model.CaseNote;
import astra.model.MedicalCase;
import astra.model.enums.CaseStatus;
import astra.repository.AlertRepository;
import astra.repository.CaseNoteRepository;
import astra.repository.MedicalCaseRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Handles the medical case workflow.
 *
 * A medical officer can create a case from an alert,
 * start working on it, add notes and close it.
 */
public class MedicalCaseService {
    private final AlertRepository alertRepository;
    private final MedicalCaseRepository caseRepository;
    private final CaseNoteRepository noteRepository;

    public MedicalCaseService(
            AlertRepository alertRepository,
            MedicalCaseRepository caseRepository,
            CaseNoteRepository noteRepository
    ) {
        this.alertRepository = alertRepository;
        this.caseRepository = caseRepository;
        this.noteRepository = noteRepository;
    }

    /**
     * Creates a medical case for an existing alert.
     */
    public MedicalCase createCase(int alertId) throws SQLException {

        Optional<Alert> alert =
                alertRepository.findById(alertId);

        if (alert.isEmpty()) {
            throw new IllegalArgumentException(
                    "Alert with ID " + alertId + " was not found."
            );
        }

        Optional<MedicalCase> existingCase =
                caseRepository.findByAlertId(alertId);

        if (existingCase.isPresent()) {
            throw new IllegalStateException(
                    "A medical case already exists for this alert."
            );
        }

        MedicalCase newCase = new MedicalCase(alertId);

        return caseRepository.save(newCase);
    }

    /**
     * Moves an open case to IN_PROGRESS.
     */
    public void startCase(int caseId) throws SQLException {

        Optional<MedicalCase> result =
                caseRepository.findById(caseId);

        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Medical case was not found."
            );
        }

        MedicalCase medicalCase = result.get();

        if (medicalCase.getStatus() == CaseStatus.CLOSED) {
            throw new IllegalStateException(
                    "A closed medical case cannot be started."
            );
        }

        if (medicalCase.getStatus() == CaseStatus.IN_PROGRESS) {
            return;
        }

        boolean updated = caseRepository.updateStatus(caseId);

        if (!updated) {
            throw new SQLException(
                    "Failed to update medical case status."
            );
        }
    }

    /**
     * Adds a note to an existing active medical case.
     */
    public CaseNote addNote(
            int caseId,
            String note
    ) throws SQLException {

        Optional<MedicalCase> result =
                caseRepository.findById(caseId);

        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Medical case was not found."
            );
        }

        MedicalCase medicalCase = result.get();

        if (medicalCase.getStatus() == CaseStatus.CLOSED) {
            throw new IllegalStateException(
                    "Cannot add notes to a closed medical case."
            );
        }

        CaseNote newNote = new CaseNote(caseId, note);

        return noteRepository.save(newNote);
    }

    /**
     * Returns all notes belonging to a medical case.
     */
    public List<CaseNote> getNotes(int caseId) throws SQLException {

        Optional<MedicalCase> result =
                caseRepository.findById(caseId);

        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Medical case was not found."
            );
        }

        return noteRepository.findByMedicalCaseId(caseId);
    }

    /**
     * Returns all medical cases.
     */
    public List<MedicalCase> getAllCases() throws SQLException {

        return caseRepository.findAll();
    }

    /**
     * Closes an active medical case.
     */
    public void closeCase(int caseId) throws SQLException {

        Optional<MedicalCase> result =
                caseRepository.findById(caseId);

        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Medical case was not found."
            );
        }

        if (result.get().getStatus() == CaseStatus.CLOSED) {
            throw new IllegalStateException(
                    "Medical case is already closed."
            );
        }

        boolean closed = caseRepository.closeCase(caseId);

        if (!closed) {
            throw new SQLException(
                    "Failed to close medical case."
            );
        }
    }
}
