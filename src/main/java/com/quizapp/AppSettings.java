package com.quizapp;

import com.quizapp.db.DatabaseConfig;
import com.quizapp.util.CSVReader;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Everything the setup wizard configures, stored in one properties file:
 * the database connection, the question bank and the reports folder.
 *
 * @param database     the MySQL connection settings
 * @param questionFile the question bank CSV, or null for the built-in question bank
 * @param reportsDir   where exported reports go, or null for {@code reports} in the working directory
 */
public record AppSettings(DatabaseConfig database, Path questionFile, Path reportsDir) {

    static final String KEY_QUESTIONS = "questions.file";
    static final String KEY_REPORTS = "reports.dir";

    /** The values the setup wizard starts with. */
    public static AppSettings defaults() {
        return new AppSettings(new DatabaseConfig("localhost", 3306, "quiz_app", "root", ""),
                null, SettingsLocation.suggestedReportsFolder());
    }

    /**
     * @throws IOException              if the file cannot be read
     * @throws IllegalArgumentException if a value in it is invalid
     */
    public static AppSettings load(Path file) throws IOException {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            props.load(in);
        }
        return new AppSettings(DatabaseConfig.fromProperties(props, file),
                optionalPath(props, KEY_QUESTIONS), optionalPath(props, KEY_REPORTS));
    }

    /**
     * Writes the settings, creating the folder if needed. On systems with POSIX permissions
     * the file is made readable by its owner only, because it holds the database password.
     */
    public void save(Path file) throws IOException {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("db.host", database.getHost());
        values.put("db.port", String.valueOf(database.getPort()));
        values.put("db.name", database.getDatabase());
        values.put("db.user", database.getUser());
        values.put("db.password", database.getPassword());
        if (questionFile != null) {
            values.put(KEY_QUESTIONS, questionFile.toAbsolutePath().toString());
        }
        if (reportsDir != null) {
            values.put(KEY_REPORTS, reportsDir.toAbsolutePath().toString());
        }

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (Writer out = Files.newBufferedWriter(file, StandardCharsets.ISO_8859_1)) {
            out.write("# Java quiz application settings, written by the setup wizard.\n");
            out.write("# The database password is stored here as plain text.\n");
            for (Map.Entry<String, String> entry : values.entrySet()) {
                out.write(escapedLine(entry.getKey(), entry.getValue()));
            }
        }
        if (FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
            Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-------"));
        }
    }

    /** The question bank to import: the chosen file, or the default file with the built-in fallback. */
    public Path questionFileOrDefault() {
        return questionFile != null ? questionFile : CSVReader.DEFAULT_EXTERNAL_FILE;
    }

    /** The folder for exported reports: the chosen folder, or {@code reports} in the working directory. */
    public Path reportsDirOrDefault() {
        return reportsDir != null ? reportsDir : Path.of("reports");
    }

    private static Path optionalPath(Properties props, String key) {
        String value = props.getProperty(key, "").trim();
        return value.isEmpty() ? null : Path.of(value);
    }

    /** One "key=value" line, escaped exactly as {@link Properties#store} does it. */
    private static String escapedLine(String key, String value) throws IOException {
        Properties single = new Properties();
        single.setProperty(key, value);
        StringWriter text = new StringWriter();
        single.store(text, null);
        StringBuilder line = new StringBuilder();
        for (String part : text.toString().split("\\R")) {
            if (!part.startsWith("#") && !part.isEmpty()) {
                line.append(part).append('\n');
            }
        }
        return line.toString();
    }
}
