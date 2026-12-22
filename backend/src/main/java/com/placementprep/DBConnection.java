package com.placementprep;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = getEnv(
            "DB_URL",
            "jdbc:mysql://localhost:3306/placementprep"
    );

    private static final String USER = getEnv(
            "DB_USER",
            "root"
    );

    private static final String PASSWORD = getEnv(
            "DB_PASSWORD",
            ""
    );

    private static String getEnv(String key, String defaultValue) {
        String value = System.getenv(key);

        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value;
    }

    public static Connection getConnection() throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC driver not found", e
            );
        }

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}
