package com.library.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class DatabaseConfig {
    private static final Properties PROPERTIES = loadProperties();

    private DatabaseConfig() {
    }

    public static String url() {
        return value("LIBRARY_DB_URL", "db.url",
                "jdbc:mysql://localhost:3306/library_management_system?serverTimezone=UTC");
    }

    public static String username() {
        return value("LIBRARY_DB_USER", "db.username", null);
    }

    public static String password() {
        return value("LIBRARY_DB_PASSWORD", "db.password", null);
    }

    private static String value(String environmentKey, String propertyKey, String fallback) {
        String environmentValue = System.getenv(environmentKey);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }
        String propertyValue = PROPERTIES.getProperty(propertyKey);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("Set " + environmentKey + " or configure " + propertyKey
                + " in application.properties.");
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
        return properties;
    }
}
