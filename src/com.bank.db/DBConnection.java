package com.bank.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Creates connections to the cloud MySQL database.
 *
 * Required environment variables:
 * DB_URL      - full JDBC URL, e.g. jdbc:mysql://host:3306/bankdb?serverTimezone=UTC
 * DB_USERNAME - database username
 * DB_PASSWORD - database password
 */
public class DBConnection {

    public static Connection getConnection() throws SQLException {
        String url = requiredEnvironmentVariable("DB_URL");
        String username = requiredEnvironmentVariable("DB_USERNAME");
        String password = requiredEnvironmentVariable("DB_PASSWORD");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J driver is missing from the application.", e);
        }

        return DriverManager.getConnection(url, username, password);
    }

    private static String requiredEnvironmentVariable(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException("Required environment variable is not configured: " + name);
        }
        return value;
    }
}
