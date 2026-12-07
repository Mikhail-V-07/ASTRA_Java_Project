package astra.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseManager {

    private static final String URL =
            "jdbc:mysql://localhost:3306/astra_db";

    private static final String USER = "root";

    private static final String PASSWORD = "YourPassword";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void testConnection() {

        String query = "SELECT DATABASE()";

        try (
                Connection connection = getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(query)
        ) {

            if (resultSet.next()) {
                System.out.println("Database connection successful!");
                System.out.println("Connected database: "
                        + resultSet.getString(1));
            }

        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}
