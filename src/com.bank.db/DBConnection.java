package com.bank.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** MySQL/TiDB connection using Render environment variables. */
public class DBConnection {
    public static Connection getConnection() throws SQLException {
        String url = required("DB_URL");
        // DB_USER is the preferred name; DB_USERNAME remains supported for
        // the Render variable already configured by this project's owner.
        String username = firstNonBlank(System.getenv("DB_USER"), System.getenv("DB_USERNAME"));
        if (username == null) throw new SQLException("Required environment variable is not configured: DB_USER (or DB_USERNAME)");
        String password = required("DB_PASSWORD");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J driver is missing.", e);
        }
        return DriverManager.getConnection(url, username, password);
    }

    private static String required(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new SQLException("Required environment variable is not configured: " + name);
        return value;
    }

    private static String firstNonBlank(String first, String second) {
        if (first != null && !first.isBlank()) return first;
        if (second != null && !second.isBlank()) return second;
        return null;
    }
}
