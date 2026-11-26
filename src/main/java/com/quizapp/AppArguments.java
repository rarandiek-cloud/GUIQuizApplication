package com.quizapp;

import com.quizapp.db.DatabaseConfig;
import com.quizapp.util.CSVReader;

import java.nio.file.Path;

/**
 * Command-line arguments of the application.
 *
 * <pre>
 *   --csv &lt;file&gt;      question bank CSV  (default data/Java_Quiz_Question_Bank.csv)
 *   --config &lt;file&gt;   database settings  (default db.properties)
 * </pre>
 */
public record AppArguments(Path csvFile, Path configFile) {

    public static final String USAGE =
            "Usage: java -jar GUIQuizApplication.jar [--csv <questions.csv>] [--config <db.properties>]";

    public static AppArguments defaults() {
        return new AppArguments(CSVReader.DEFAULT_EXTERNAL_FILE, DatabaseConfig.DEFAULT_FILE);
    }

    /**
     * @throws IllegalArgumentException if an argument is unknown or a value is missing
     */
    public static AppArguments parse(String[] args) {
        Path csv = CSVReader.DEFAULT_EXTERNAL_FILE;
        Path config = DatabaseConfig.DEFAULT_FILE;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--csv" -> csv = Path.of(valueAfter(args, i++));
                case "--config" -> config = Path.of(valueAfter(args, i++));
                default -> throw new IllegalArgumentException("Unknown argument: " + arg);
            }
        }
        return new AppArguments(csv, config);
    }

    private static String valueAfter(String[] args, int index) {
        if (index + 1 >= args.length || args[index + 1].startsWith("--")) {
            throw new IllegalArgumentException("Missing value after " + args[index]);
        }
        return args[index + 1];
    }
}
