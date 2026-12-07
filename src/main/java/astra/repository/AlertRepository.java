package astra.repository;

import astra.database.DatabaseManager;
import astra.model.Alert;
import astra.model.enums.AlertStatus;
import astra.model.enums.AlertType;
import astra.model.enums.MeasurementType;
import astra.model.enums.Severity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AlertRepository {

    // to save new Alert
    public Alert save(Alert alert) throws SQLException {

        String sql = """
                INSERT INTO alerts
                (measurement_id, type, severity, message, alert_timestamp, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            statement.setInt(1, alert.getMeasurementId());
            statement.setString(2, alert.getType().name());
            statement.setString(3, alert.getSeverity().name());
            statement.setString(4, alert.getMessage());
            statement.setTimestamp(
                    5, Timestamp.valueOf(alert.getTimestamp()));
            statement.setString(6, alert.getStatus().name());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {

                    int generatedId = keys.getInt(1);

                    return new Alert(
                            generatedId,
                            alert.getCrewMemberId(),
                            alert.getMeasurementId(),
                            alert.getMeasurementType(),
                            alert.getType(),
                            alert.getSeverity(),
                            alert.getMessage(),
                            alert.getTimestamp(),
                            alert.getStatus()
                    );
                }
            }
        }

        throw new SQLException("Failed to save alert: generated ID was not returned.");
    }

    // find using ID number
    public Optional<Alert> findById(int id) throws SQLException {

        String sql = """
                SELECT a.*, m.crew_member_id, m.type AS measurement_type
                FROM alerts a
                JOIN measurements m ON a.measurement_id = m.id
                WHERE a.id = ?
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


    // find all alerts for particular crew member by his ID
    public List<Alert> findByCrewMemberId(int crewMemberId)
            throws SQLException {

        String sql = """
                SELECT a.*, m.crew_member_id, m.type AS measurement_type
                FROM alerts a
                JOIN measurements m ON a.measurement_id = m.id
                WHERE m.crew_member_id = ?
                ORDER BY a.alert_timestamp DESC
                """;

        List<Alert> alerts = new ArrayList<>();

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, crewMemberId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    alerts.add(mapRow(resultSet));
                }
            }
        }

        return alerts;
    }


    // find all alerts
    public List<Alert> findAll() throws SQLException {

        String sql = """
                SELECT a.*, m.crew_member_id, m.type AS measurement_type
                FROM alerts a
                JOIN measurements m ON a.measurement_id = m.id
                ORDER BY a.alert_timestamp DESC
                """;

        List<Alert> alerts = new ArrayList<>();

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {
                alerts.add(mapRow(resultSet));
            }
        }

        return alerts;
    }


    // change status of alert
    public boolean updateStatus(int alertId, AlertStatus status)
            throws SQLException {

        String sql = """
                UPDATE alerts
                SET status = ?
                WHERE id = ?
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, status.name());
            statement.setInt(2, alertId);

            return statement.executeUpdate() > 0;
        }
    }


    // SQL string to object
    private Alert mapRow(ResultSet resultSet) throws SQLException {

        return new Alert(
                resultSet.getInt("id"),
                resultSet.getInt("crew_member_id"),
                resultSet.getInt("measurement_id"),
                MeasurementType.valueOf(
                        resultSet.getString("measurement_type")),
                AlertType.valueOf(resultSet.getString("type")),
                Severity.valueOf(resultSet.getString("severity")),
                resultSet.getString("message"),
                resultSet.getTimestamp("alert_timestamp").toLocalDateTime(),
                AlertStatus.valueOf(resultSet.getString("status"))
        );
    }
}
