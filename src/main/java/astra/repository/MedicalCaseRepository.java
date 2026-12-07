package astra.repository;

import astra.database.DatabaseManager;
import astra.model.MedicalCase;
import astra.model.enums.CaseStatus;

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
 * Handles database operations related to medical cases.
 *
 * This repository is responsible for storing and retrieving
 * MedicalCase objects from the medical_cases table.
 */
public class MedicalCaseRepository {

    // --------------------------------------------------
    // SAVE
    // --------------------------------------------------

    /**
     * Saves a new medical case in the database.
     *
     * @param medicalCase medical case to save
     * @return a new MedicalCase object containing the generated database ID
     * @throws SQLException if the database operation fails
     */
    public MedicalCase save(MedicalCase medicalCase) throws SQLException {

        String sql = """
                INSERT INTO medical_cases
                (alert_id, status, created_at, closed_at)
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS
                )
        ) {

            statement.setInt(1, medicalCase.getAlertId());
            statement.setString(2, medicalCase.getStatus().name());

            statement.setTimestamp(
                    3,
                    Timestamp.valueOf(medicalCase.getCreatedAt())
            );

            if (medicalCase.getClosedAt() == null) {
                statement.setNull(
                        4,
                        java.sql.Types.TIMESTAMP
                );
            } else {
                statement.setTimestamp(
                        4,
                        Timestamp.valueOf(medicalCase.getClosedAt())
                );
            }

            statement.executeUpdate();

            // Retrieve the ID generated automatically by MySQL.
            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {

                    int generatedId = keys.getInt(1);

                    return new MedicalCase(
                            generatedId,
                            medicalCase.getAlertId(),
                            medicalCase.getStatus(),
                            medicalCase.getCreatedAt(),
                            medicalCase.getClosedAt()
                    );
                }
            }
        }

        throw new SQLException(
                "Failed to save medical case: generated ID was not returned."
        );
    }


    // --------------------------------------------------
    // FIND BY ID
    // --------------------------------------------------

    /**
     * Finds a medical case by its database ID.
     *
     * @param id medical case ID
     * @return Optional containing the case if found
     */
    public Optional<MedicalCase> findById(int id) throws SQLException {

        String sql = """
                SELECT *
                FROM medical_cases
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
    // FIND BY ALERT ID
    // --------------------------------------------------

    /**
     * Finds the medical case associated with a specific alert.
     *
     * The database UNIQUE constraint on alert_id ensures
     * that an alert cannot have multiple medical cases.
     *
     * @param alertId associated alert ID
     * @return Optional containing the case if found
     */
    public Optional<MedicalCase> findByAlertId(int alertId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM medical_cases
                WHERE alert_id = ?
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, alertId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }


    // --------------------------------------------------
    // FIND ALL
    // --------------------------------------------------

    /**
     * Retrieves all medical cases ordered by creation time.
     *
     * @return list of all medical cases
     */
    public List<MedicalCase> findAll() throws SQLException {

        String sql = """
                SELECT *
                FROM medical_cases
                ORDER BY created_at DESC
                """;

        List<MedicalCase> cases = new ArrayList<>();

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {
                cases.add(mapRow(resultSet));
            }
        }

        return cases;
    }


    // --------------------------------------------------
    // UPDATE STATUS
    // --------------------------------------------------

    /**
     * Changes a medical case status to IN_PROGRESS.
     *
     * Closed cases cannot be moved back to an active state.
     *
     * @param caseId medical case ID
     * @return true if a record was updated
     */
    public boolean updateStatus(int caseId) throws SQLException {

        String sql = """
                UPDATE medical_cases
                SET status = ?
                WHERE id = ?
                  AND status != ?
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    CaseStatus.IN_PROGRESS.name()
            );

            statement.setInt(2, caseId);

            statement.setString(
                    3,
                    CaseStatus.CLOSED.name()
            );

            return statement.executeUpdate() > 0;
        }
    }


    // --------------------------------------------------
    // CLOSE CASE
    // --------------------------------------------------

    /**
     * Closes a medical case and records its closure timestamp.
     *
     * Both fields are updated in a single SQL statement
     * to keep the database record consistent.
     *
     * @param caseId medical case ID
     * @return true if the case was successfully closed
     */
    public boolean closeCase(int caseId) throws SQLException {

        String sql = """
                UPDATE medical_cases
                SET status = ?,
                    closed_at = CURRENT_TIMESTAMP
                WHERE id = ?
                  AND status != ?
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    CaseStatus.CLOSED.name()
            );

            statement.setInt(2, caseId);

            statement.setString(
                    3,
                    CaseStatus.CLOSED.name()
            );

            return statement.executeUpdate() > 0;
        }
    }


    // --------------------------------------------------
    // RESULT SET MAPPING
    // --------------------------------------------------

    /**
     * Converts a database row into a MedicalCase object.
     *
     * @param resultSet current database result row
     * @return mapped MedicalCase object
     */
    private MedicalCase mapRow(ResultSet resultSet) throws SQLException {

        Timestamp closedTimestamp =
                resultSet.getTimestamp("closed_at");

        return new MedicalCase(
                resultSet.getInt("id"),
                resultSet.getInt("alert_id"),
                CaseStatus.valueOf(resultSet.getString("status")),
                resultSet.getTimestamp("created_at").toLocalDateTime(),
                closedTimestamp == null
                        ? null
                        : closedTimestamp.toLocalDateTime()
        );
    }
}
