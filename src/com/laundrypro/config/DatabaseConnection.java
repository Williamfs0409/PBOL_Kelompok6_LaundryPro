package com.laundrypro.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Creates PostgreSQL connections using the local db.properties file. */
public final class DatabaseConnection {
    private static final String CONFIG_FILE = "db.properties";
    private static final String URL_PROPERTY = "db.url";
    private static final String USER_PROPERTY = "db.user";
    private static final String PASSWORD_PROPERTY = "db.password";

    private DatabaseConnection() {
        // Utility class; instances are not needed.
    }

    public static Connection getConnection() throws SQLException {
        Properties properties = loadProperties();
        String url = requireProperty(properties, URL_PROPERTY);
        String user = requireProperty(properties, USER_PROPERTY);
        String password = requireProperty(properties, PASSWORD_PROPERTY);
        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadProperties() throws SQLException {
        Properties properties = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            properties.load(input);
        } catch (IOException exception) {
            throw new SQLException(
                    "Tidak dapat membaca db.properties. Salin db.properties.example dan isi konfigurasi lokal.",
                    exception);
        }
        return properties;
    }

    private static String requireProperty(Properties properties, String key) throws SQLException {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new SQLException("Properti wajib belum diisi: " + key);
        }
        return value.trim();
    }
}

