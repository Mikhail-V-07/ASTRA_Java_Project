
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import java.time.LocalDateTime;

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


    /**
     * Returns all measurements of a specific type for a crew member,
     * ordered chronologically from oldest to newest.
     *
     * @param crewMemberId the crew member identifier
     * @param type the measurement type
     * @return chronological list of measurements
     * @throws SQLException if a database access error occurs
     */
    public List<Measurement> findByCrewMemberIdAndType(
            int crewMemberId,
            MeasurementType type
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM measurements
                WHERE crew_member_id = ?
                  AND type = ?
                ORDER BY timestamp ASC, id ASC
                """;

        List<Measurement> measurements = new ArrayList<>();

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, crewMemberId);
            statement.setString(2, type.name());

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    measurements.add(mapRow(resultSet));
                }
            }
        }

        return measurements;
    }


    /**
     * Returns measurements of a specific type within a given time interval.
     * The start timestamp is inclusive and the end timestamp is exclusive.
     *
     * @param crewMemberId the crew member identifier
     * @param type the measurement type
     * @param start the beginning of the time interval
     * @param end the end of the time interval
     * @return chronological list of measurements
     * @throws SQLException if a database access error occurs
     */
    public List<Measurement> findByCrewMemberIdAndTypeBetween(
            int crewMemberId,
            MeasurementType type,
            LocalDateTime start,
            LocalDateTime end
    ) throws SQLException {

        if (start == null || end == null) {
            throw new IllegalArgumentException(
                    "Start and end timestamps cannot be null."
            );
        }

        if (!start.isBefore(end)) {
            throw new IllegalArgumentException(
                    "Start timestamp must be before end timestamp."
            );
        }

        String sql = """
                SELECT *
                FROM measurements
                WHERE crew_member_id = ?
                  AND type = ?
                  AND timestamp >= ?
                  AND timestamp < ?
                ORDER BY timestamp ASC, id ASC
                """;// in ascending order

        List<Measurement> measurements = new ArrayList<>();

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, crewMemberId);
            statement.setString(2, type.name());
            statement.setTimestamp(3, Timestamp.valueOf(start));
            statement.setTimestamp(4, Timestamp.valueOf(end));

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
                """; //in descending order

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
