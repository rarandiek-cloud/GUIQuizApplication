package com.quizapp.db;

import java.net.ConnectException;
import java.net.UnknownHostException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Checks connection settings without changing anything: it connects to the server, reads its
 * version and looks whether the database exists. Used by the setup wizard's "Test connection".
 */
public final class ConnectionCheck {

    /**
     * @param serverVersion  the MySQL server version, e.g. "8.4.3"
     * @param databaseExists whether the configured database is already there
     */
    public record Result(String serverVersion, boolean databaseExists) {
    }

    private ConnectionCheck() {
    }

    /**
     * @throws SQLException if the server cannot be reached or refuses the login
     */
    public static Result run(DatabaseConfig config) throws SQLException {
        try (Connection conn = DriverManager.getConnection(
                config.getServerUrl(), config.getUser(), config.getPassword())) {
            String version;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT VERSION()")) {
                rs.next();
                version = rs.getString(1);
            }
            boolean exists;
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT 1 FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = ?")) {
                stmt.setString(1, config.getDatabase());
                try (ResultSet rs = stmt.executeQuery()) {
                    exists = rs.next();
                }
            }
            return new Result(version, exists);
        }
    }

    /**
     * Turns a connection error into a sentence that says what went wrong and what to check.
     */
    public static String describe(SQLException e, DatabaseConfig config) {
        String where = config.getHost() + ":" + config.getPort();
        if (e.getErrorCode() == 1045) {
            return "MySQL didn't accept the user name and password. Check them and try again.";
        }
        if (e.getErrorCode() == 1044) {
            return "The user " + config.getUser() + " isn't allowed to use the database "
                    + config.getDatabase() + ". Use another user or database name.";
        }
        if (isUnreachable(e)) {
            return "We couldn't reach a MySQL server at " + where + ". Check that MySQL is running "
                    + "and that the host and port are right.";
        }
        return "MySQL reported a problem: " + e.getMessage();
    }

    private static boolean isUnreachable(SQLException e) {
        String state = e.getSQLState();
        if (state != null && state.startsWith("08")) {
            return true;
        }
        for (Throwable cause = e.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof ConnectException || cause instanceof UnknownHostException) {
                return true;
            }
        }
        return false;
    }
}
