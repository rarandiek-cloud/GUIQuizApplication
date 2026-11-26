package com.quizapp.db;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens and closes the JDBC connection and creates the database and tables.
 */
public class DatabaseManager implements AutoCloseable {

    private static final String SCHEMA_RESOURCE = "/schema.sql";

    private final DatabaseConfig config;
    private Connection connection;

    public DatabaseManager(DatabaseConfig config) {
        this.config = config;
    }

    /**
     * Connects to the MySQL server, creates the database if it does not exist
     * and creates the tables from {@code schema.sql}.
     *
     * @throws SQLException if the server cannot be reached or a statement fails
     * @throws IOException  if schema.sql cannot be read
     */
    public void connect() throws SQLException, IOException {
        if (isConnected()) {
            return;
        }

        Connection conn = DriverManager.getConnection(
                config.getServerUrl(), config.getUser(), config.getPassword());
        try {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + config.getDatabase()
                        + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            }
            conn.setCatalog(config.getDatabase());
            createTables(conn);
        } catch (SQLException | IOException e) {
            conn.close();
            throw e;
        }

        this.connection = conn;
    }

    private void createTables(Connection conn) throws SQLException, IOException {
        String schema = readSchema();
        try (Statement stmt = conn.createStatement()) {
            for (String sql : schema.split(";")) {
                String trimmed = stripComments(sql).trim();
                if (!trimmed.isEmpty()) {
                    stmt.executeUpdate(trimmed);
                }
            }
        }
    }

    private static String readSchema() throws IOException {
        try (InputStream in = DatabaseManager.class.getResourceAsStream(SCHEMA_RESOURCE)) {
            if (in == null) {
                throw new FileNotFoundException("Missing resource " + SCHEMA_RESOURCE);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String stripComments(String sql) {
        StringBuilder sb = new StringBuilder();
        for (String line : sql.split("\\R")) {
            if (!line.trim().startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    /**
     * @return the open connection
     * @throws SQLException if {@link #connect()} has not been called successfully
     */
    public Connection getConnection() throws SQLException {
        if (connection == null) {
            throw new SQLException("Not connected to the database");
        }
        return connection;
    }

    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public DatabaseConfig getConfig() {
        return config;
    }

    /**
     * Closes the database connection. Safe to call more than once.
     */
    @Override
    public void close() {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
            System.out.println("[DatabaseManager] Database connection closed.");
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Error while closing connection: " + e.getMessage());
        } finally {
            connection = null;
        }
    }
}
