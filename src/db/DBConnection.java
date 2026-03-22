package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton class for managing MySQL database connection.
 * Uses JDBC to connect to the college_mgmt database.
 */
public class DBConnection {

    // Database configuration — update these if your MySQL setup differs
    private static final String URL = "jdbc:mysql://localhost:3306/college_mgmt";
    private static final String USER = "root";
    private static final String PASSWORD = "1234";  // Set your MySQL root password here

    private static Connection connection = null;

    /**
     * Returns a singleton database connection.
     * Creates a new connection if one doesn't exist or is closed.
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Add mysql-connector-j JAR to classpath.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Closes the database connection if it's open.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
