package astra.repository;

import astra.database.DatabaseManager;
import astra.model.CaseNote;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handles database operations for medical case notes.
 *
 * Notes are stored as historical records and are not modified
 * after creation in this version of ASTRA.
 */
public class CaseNoteRepository {

    // --------------------------------------------------
    // SAVE
    // --------------------------------------------------

    /**
     * Saves a new note associated with a medical case.
     *
     * @param caseNote note to save
     * @return a new CaseNote object containing the generated database ID
     */
    public CaseNote save(CaseNote caseNote) throws SQLException {

        String sql = """
                INSERT INTO case_notes
                (medical_case_id, note, created_at)
                VALUES (?, ?, ?)
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS
                )
        ) {

            statement.setInt(1, caseNote.getMedicalCaseId());
            statement.setString(2, caseNote.getNote());

            statement.setTimestamp(
                    3,
                    Timestamp.valueOf(caseNote.getCreatedAt())
            );

            statement.executeUpdate();

            // Retrieve the ID generated automatically by MySQL.
            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {

                    int generatedId = keys.getInt(1);

                    return new CaseNote(
                            generatedId,
                            caseNote.getMedicalCaseId(),
                            caseNote.getNote(),
                            caseNote.getCreatedAt()
                    );
                }
            }
        }

        throw new SQLException(
                "Failed to save case note: generated ID was not returned."
        );
    }


    // --------------------------------------------------
    // FIND BY ID
    // --------------------------------------------------

    /**
     * Finds a note by its database ID.
     *
     * @param id note ID
     * @return Optional containing the note if found
     */
    public Optional<CaseNote> findById(int id) throws SQLException {

        String sql = """
                SELECT *
                FROM case_notes
                WHERE id = ?
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }


    // --------------------------------------------------
    // FIND BY MEDICAL CASE ID
    // --------------------------------------------------

    /**
     * Retrieves all notes belonging to a specific medical case.
     *
     * Notes are ordered chronologically from oldest to newest.
     *
     * @param medicalCaseId associated medical case ID
     * @return list of notes belonging to the case
     */
    public List<CaseNote> findByMedicalCaseId(int medicalCaseId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM case_notes
                WHERE medical_case_id = ?
                ORDER BY created_at ASC, id ASC
                """;

        List<CaseNote> notes = new ArrayList<>();
        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, medicalCaseId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    notes.add(mapRow(resultSet));
                }
            }
        }

        return notes;
    }


    // --------------------------------------------------
    // RESULT SET MAPPING
    // --------------------------------------------------

    /**
     * Converts a database row into a CaseNote object.
     *
     * @param resultSet current database result row
     * @return mapped CaseNote object
     */
    private CaseNote mapRow(ResultSet resultSet) throws SQLException {

        return new CaseNote(
                resultSet.getInt("id"),
                resultSet.getInt("medical_case_id"),
                resultSet.getString("note"),
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
