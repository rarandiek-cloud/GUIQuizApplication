package com.quizapp;

import java.nio.file.Path;

/**
 * Command-line arguments of the application. Both are optional; without them the app finds
 * its settings by itself (see {@link SettingsLocation}) and opens the setup wizard if there are none.
 *
 * <pre>
 *   --csv &lt;file&gt;      question bank CSV  (overrides the one in the settings)
 *   --config &lt;file&gt;   settings file      (default: see SettingsLocation)
 * </pre>
 *
 * @param csvFile    the question bank given on the command line, or null
 * @param configFile the settings file given on the command line, or null
 */
public record AppArguments(Path csvFile, Path configFile) {

    public static final String USAGE =
            "Usage: java -jar GUIQuizApplication.jar [--csv <questions.csv>] [--config <db.properties>]";

    public static AppArguments defaults() {
        return new AppArguments(null, null);
    }

    /**
     * @throws IllegalArgumentException if an argument is unknown or a value is missing
     */
    public static AppArguments parse(String[] args) {
        Path csv = null;
        Path config = null;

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
