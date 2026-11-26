package com.quizapp.db;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Database connection settings, read from the settings file ({@code db.properties},
 * see {@code db.properties.example} and {@link com.quizapp.SettingsLocation}).
 */
public class DatabaseConfig {

    private final String host;
    private final int port;
    private final String database;
    private final String user;
    private final String password;

    public DatabaseConfig(String host, int port, String database, String user, String password) {
        if (!isValidPort(port)) {
            throw new IllegalArgumentException("Database port must be between 1 and 65535 but was " + port);
        }
        // The database name is used directly in CREATE DATABASE, so only allow safe identifiers.
        if (!isValidDatabaseName(database)) {
            throw new IllegalArgumentException(
                    "Database name may only contain letters, digits and underscores: " + database);
        }
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
    }

    /**
     * Loads the settings from a properties file. Missing keys use the defaults
     * localhost:3306, database quiz_app, user root, empty password.
     *
     * @throws IOException              if the file exists but cannot be read
     * @throws IllegalArgumentException if a value is invalid (e.g. a non-numeric port)
     */
    public static DatabaseConfig load(Path file) throws IOException {
        Properties props = new Properties();

        try (InputStream in = new FileInputStream(file.toFile())) {
            props.load(in);
        } catch (FileNotFoundException e) {
            System.err.println("[DatabaseConfig] " + file.toAbsolutePath()
                    + " not found - using default connection settings.");
        }
        return fromProperties(props, file);
    }

    /**
     * Reads the settings from already loaded properties. Missing keys use the defaults.
     *
     * @param source where the properties came from, for error messages
     * @throws IllegalArgumentException if a value is invalid (e.g. a non-numeric port)
     */
    public static DatabaseConfig fromProperties(Properties props, Path source) {
        String portText = props.getProperty("db.port", "3306").trim();
        int port;
        try {
            port = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid db.port '" + portText + "' in " + source + " - it must be a number.", e);
        }

        return new DatabaseConfig(
                props.getProperty("db.host", "localhost").trim(),
                port,
                props.getProperty("db.name", "quiz_app").trim(),
                props.getProperty("db.user", "root").trim(),
                props.getProperty("db.password", ""));
    }

    /** @return true if the port is between 1 and 65535 */
    public static boolean isValidPort(int port) {
        return port >= 1 && port <= 65535;
    }

    /**
     * The database name is used directly in CREATE DATABASE, so only letters, digits and
     * underscores are allowed.
     */
    public static boolean isValidDatabaseName(String name) {
        return name != null && name.matches("[A-Za-z0-9_]+");
    }

    /** URL of the MySQL server without selecting a database. */
    public String getServerUrl() {
        return "jdbc:mysql://" + host + ":" + port
                + "/?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&connectTimeout=5000";
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getDatabase() {
        return database;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }
}
