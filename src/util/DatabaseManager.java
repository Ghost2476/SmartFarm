package util;

import java.sql.*;

public class DatabaseManager {
    // === EDIT HERE if your setup differs (also in README) ===
    private static final String URL = "jdbc:mysql://localhost:3306/smartfarm";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static Connection connection = null;

    private DatabaseManager() { }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Database connection successful.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL driver not found. Check your .jar file.", e);
            }
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null) {
                connection.close();
                connection = null;
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing the connection: " + e.getMessage());
        }
    }
}