package astra.repository;

import astra.database.DatabaseManager;
import astra.model.CrewMember;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CrewMemberRepository {

    // adds new crew member to the database
    public CrewMember save(CrewMember member) throws SQLException {

        String sql = """
                INSERT INTO crew_members
                (name, age, gender, height_cm, weight_kg, crew_position)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (
                // connect to the MySQL
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)
                //we ask SQL to return automatic created ID
        ) {

            statement.setString(1, member.getName());
            statement.setInt(2, member.getAge());
            statement.setString(3, String.valueOf(member.getGender()));
            statement.setDouble(4, member.getHeight());
            statement.setDouble(5, member.getWeight());
            statement.setString(6, member.getPosition());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                //we receive our generated ID-number

                if (keys.next()) {

                    int generatedId = keys.getInt(1);
                    // and create new object using this real id
                    return new CrewMember(
                            generatedId,
                            member.getName(),
                            member.getAge(),
                            member.getGender(),
                            member.getHeight(),
                            member.getWeight(),
                            member.getPosition()
                    );
                }
            }
        }

        throw new SQLException("Failed to save crew member: generated ID was not returned.");
    }


    // to find particular member using his ID-number
    public Optional<CrewMember> findById(int id) throws SQLException {
        // optional because we can not to have such member, so it will be empty
        String sql = """
                SELECT *
                FROM crew_members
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

    // download all crew

    public List<CrewMember> findAll() throws SQLException {

        String sql = """
                SELECT *
                FROM crew_members
                ORDER BY id
                """;

        List<CrewMember> members = new ArrayList<>();

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {
                members.add(mapRow(resultSet));
            }
        }

        return members;
    }

    //change some data for particular crew member

    public boolean update(CrewMember member) throws SQLException {

        String sql = """
                UPDATE crew_members
                SET name = ?,
                    age = ?,
                    gender = ?,
                    height_cm = ?,
                    weight_kg = ?,
                    crew_position = ?
                WHERE id = ?
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, member.getName());
            statement.setInt(2, member.getAge());
            statement.setString(3, String.valueOf(member.getGender()));
            statement.setDouble(4, member.getHeight());
            statement.setDouble(5, member.getWeight());
            statement.setString(6, member.getPosition());
            statement.setInt(7, member.getId());

            return statement.executeUpdate() > 0;
        }
    }



    //delete crew member by ID number
    public boolean deleteById(int id) throws SQLException {

        String sql = """
                DELETE FROM crew_members
                WHERE id = ?
                """;

        try (
                Connection connection = DatabaseManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    // this method converts string from SQL to java object
    private CrewMember mapRow(ResultSet resultSet) throws SQLException {

        return new CrewMember(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getInt("age"),
                resultSet.getString("gender").charAt(0),
                resultSet.getDouble("height_cm"),
                resultSet.getDouble("weight_kg"),
                resultSet.getString("crew_position")
        );
    }
}
