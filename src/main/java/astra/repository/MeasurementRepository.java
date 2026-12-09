package astra.repository;

import astra.database.DatabaseManager;
import astra.model.Measurement;
import astra.model.enums.DataOrigin;
import astra.model.enums.MeasurementType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MeasurementRepository {

    // to save the measurement
    public Measurement save(Measurement measurement) throws SQLException {

        String sql = """
                INSERT INTO measurements
                (crew_member_id, type, value, timestamp, origin)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            statement.setInt(1, measurement.getCrewMemberId());
            statement.setString(2, measurement.getType().name());
            statement.setDouble(3, measurement.getValue());
            statement.setTimestamp(
                    4, Timestamp.valueOf(measurement.getTimestamp()));
            statement.setString(5, measurement.getOrigin().name());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {

                    int generatedId = keys.getInt(1);

                    return new Measurement(
                            generatedId,
                            measurement.getCrewMemberId(),
                            measurement.getType(),
                            measurement.getValue(),
                            measurement.getTimestamp(),
                            measurement.getOrigin()
                    );
                }
            }
        }

        throw new SQLException("Failed to save measurement: generated ID was not returned.");
    }

    // to find particular measurement using its id number
    public Optional<Measurement> findById(int id) throws SQLException {

        String sql = """
                SELECT *
                FROM measurements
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


    // to receive measurements of particular crew member
    public List<Measurement> findByCrewMemberId(int crewMemberId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM measurements
                WHERE crew_member_id = ?
                ORDER BY timestamp DESC
                """;

        List<Measurement> measurements = new ArrayList<>();

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, crewMemberId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    measurements.add(mapRow(resultSet));
                }
            }
        }

        return measurements;
    }

    public List<Measurement> findByCrewMemberAndTypeBetween(
            int crewMemberId,
            MeasurementType type,
            LocalDateTime from,
            LocalDateTime to
    ) throws SQLException {

        List<Measurement> measurements = new ArrayList<>();

        String sql = """
            SELECT *
            FROM measurements
            WHERE crew_member_id = ?
              AND type = ?
              AND timestamp BETWEEN ? AND ?
            ORDER BY timestamp ASC, id ASC
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, crewMemberId);
            statement.setString(2, type.name());
            statement.setTimestamp(3, Timestamp.valueOf(from));
            statement.setTimestamp(4, Timestamp.valueOf(to));

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    measurements.add(mapRow(resultSet));
                }
            }
        }

        return measurements;
    }

    // to get all measurements
    public List<Measurement> findAll() throws SQLException {

        String sql = """
                SELECT *
                FROM measurements
                ORDER BY timestamp DESC
                """;

        List<Measurement> measurements = new ArrayList<>();

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {
                measurements.add(mapRow(resultSet));
            }
        }

        return measurements;
    }


    // helper function, SQL to object
    private Measurement mapRow(ResultSet resultSet) throws SQLException {

        return new Measurement(
                resultSet.getInt("id"),
                resultSet.getInt("crew_member_id"),
                MeasurementType.valueOf(resultSet.getString("type")),
                resultSet.getDouble("value"),
                resultSet.getTimestamp("timestamp").toLocalDateTime(),
                DataOrigin.valueOf(resultSet.getString("origin"))
        );
    }
}
