package com.charity.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String HOST = setting("charity.db.host", "CHARITY_DB_HOST", "localhost");
    private static final int PORT = Integer.parseInt(setting("charity.db.port", "CHARITY_DB_PORT", "1433"));
    private static final String DB_NAME = setting("charity.db.name", "CHARITY_DB_NAME", "CharityDB");
    private static final String USERNAME = setting("charity.db.username", "CHARITY_DB_USERNAME", "sa");
    private static final String PASSWORD = setting("charity.db.password", "CHARITY_DB_PASSWORD", "");

    private static Connection connection;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                String url = String.format(
                        "jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=true;trustServerCertificate=true",
                        HOST, PORT, DB_NAME
                );
                connection = DriverManager.getConnection(url, USERNAME, PASSWORD);
            }
            return connection;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to connect to SQL Server database " + DB_NAME, e);
        }
    }

    private static String setting(String property, String environmentVariable, String defaultValue) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(environmentVariable);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }
}