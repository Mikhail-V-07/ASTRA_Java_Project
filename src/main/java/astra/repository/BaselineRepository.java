package astra.repository;

import astra.analytics.enums.BaselineType;
import astra.analytics.model.BaselineSnapshot;
import astra.database.DatabaseManager;
import astra.model.enums.MeasurementType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BaselineRepository {

    public BaselineSnapshot save(BaselineSnapshot snapshot) throws SQLException {

        String sql = """
                INSERT INTO baseline_history (
                    crew_member_id,
                    measurement_type,
                    baseline_type,
                    mean_value,
                    standard_deviation,
                    sample_count,
                    period_start,
                    period_end,
                    created_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, snapshot.getCrewMemberId());
            statement.setString(2, snapshot.getMeasurementType().name());
            statement.setString(3, snapshot.getBaselineType().name());
            statement.setDouble(4, snapshot.getMean());
            statement.setDouble(5, snapshot.getStandardDeviation());
            statement.setInt(6, snapshot.getSampleCount());
            statement.setTimestamp(7, Timestamp.valueOf(snapshot.getPeriodStart()));
            statement.setTimestamp(8, Timestamp.valueOf(snapshot.getPeriodEnd()));
            statement.setTimestamp(9, Timestamp.valueOf(snapshot.getCreatedAt()));

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return snapshot.withId(keys.getInt(1));
                }
            }
        }

        throw new SQLException("Could not retrieve generated baseline ID.");
    }

    public Optional<BaselineSnapshot> findById(int id) throws SQLException {

        String sql = "SELECT * FROM baseline_history WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<BaselineSnapshot> findByCrewMemberAndType(
            int crewMemberId,
            MeasurementType measurementType
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM baseline_history
                WHERE crew_member_id = ?
                  AND measurement_type = ?
                ORDER BY created_at ASC, id ASC
                """;

        List<BaselineSnapshot> snapshots = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, crewMemberId);
            statement.setString(2, measurementType.name());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    snapshots.add(mapRow(resultSet));
                }
            }
        }

        return snapshots;
    }

    public Optional<BaselineSnapshot> findLatest(
            int crewMemberId,
            MeasurementType measurementType,
            BaselineType baselineType
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM baseline_history
                WHERE crew_member_id = ?
                  AND measurement_type = ?
                  AND baseline_type = ?
                ORDER BY created_at DESC, id DESC
                LIMIT 1
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, crewMemberId);
            statement.setString(2, measurementType.name());
            statement.setString(3, baselineType.name());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<BaselineSnapshot> findAll() throws SQLException {

        String sql = """
                SELECT *
                FROM baseline_history
                ORDER BY created_at ASC, id ASC
                """;

        List<BaselineSnapshot> snapshots = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                snapshots.add(mapRow(resultSet));
            }
        }

        return snapshots;
    }

    private BaselineSnapshot mapRow(ResultSet resultSet) throws SQLException {

        return new BaselineSnapshot(
                resultSet.getInt("id"),
                resultSet.getInt("crew_member_id"),
                MeasurementType.valueOf(resultSet.getString("measurement_type")),
                BaselineType.valueOf(resultSet.getString("baseline_type")),
                resultSet.getDouble("mean_value"),
                resultSet.getDouble("standard_deviation"),
                resultSet.getInt("sample_count"),
                resultSet.getTimestamp("period_start").toLocalDateTime(),
                resultSet.getTimestamp("period_end").toLocalDateTime(),
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );
    }
}