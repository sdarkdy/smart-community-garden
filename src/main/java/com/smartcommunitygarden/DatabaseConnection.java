package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/smart_community_garden";

    private static final String USER = "garden_app";

    private static final String PASSWORD = "your_mysql_password";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection.isValid(5);
        } catch (SQLException e) {
            System.err.println(
                    "Database connection error: " + e.getMessage());
            return false;
        }
    }
}