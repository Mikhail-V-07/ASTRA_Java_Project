package astra.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a note written by a medical officer
 * during the investigation of a medical case.
 * Notes provide a chronological record of case-related observations.
 */

public class CaseNote {

    // why they are final? because you shouldn't change your notes after you write them
    private final int id;
    private final int medicalCaseId;
    private final String note;
    private final LocalDateTime createdAt;


    /**
     * Constructor for creating a new case note.
     * The database assigns the ID after the note is saved.
     *
     * @param medicalCaseId ID of the medical case
     * @param note note content
     */
    public CaseNote(int medicalCaseId, String note) {
        this(
                0,
                medicalCaseId,
                note,
                LocalDateTime.now()
        );
    }


    /**
     * Constructor for restoring a note from the database.
     *
     * @param id database-generated note ID
     * @param medicalCaseId associated medical case ID
     * @param note note content
     * @param createdAt note creation timestamp
     */
    public CaseNote(
            int id,
            int medicalCaseId,
            String note,
            LocalDateTime createdAt
    ) {

        if (id < 0) {
            throw new IllegalArgumentException("Note ID cannot be negative.");
        }

        if (medicalCaseId <= 0) {
            throw new IllegalArgumentException(
                    "Medical case ID must be positive."
            );
        }

        if (note == null || note.isBlank()) {
            throw new IllegalArgumentException(
                    "Note content cannot be empty."
            );
        }

        this.id = id;
        this.medicalCaseId = medicalCaseId;
        this.note = note.trim();
        this.createdAt = Objects.requireNonNull(
                createdAt,
                "Creation timestamp cannot be null."
        );
    }


    // --------------------------------------------------
    // GETTERS
    // --------------------------------------------------

    public int getId() {
        return id;
    }

    public int getMedicalCaseId() {
        return medicalCaseId;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
