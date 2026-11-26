package com.quizapp;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Decides which settings file the app uses, so it also works when the jar is double-clicked
 * and the working directory is unknown:
 * <ol>
 *   <li>the file given with {@code --config};</li>
 *   <li>otherwise {@code db.properties} in the working directory, if there is one;</li>
 *   <li>otherwise {@code db.properties} in the user's settings folder, for example
 *       {@code %APPDATA%\JavaQuizApp} on Windows. The setup wizard saves there.</li>
 * </ol>
 */
public final class SettingsLocation {

    public static final String FILE_NAME = "db.properties";

    private SettingsLocation() {
    }

    /** @param explicit the file given with {@code --config}, or null */
    public static Path resolve(Path explicit) {
        if (explicit != null) {
            return explicit.toAbsolutePath();
        }
        Path workingDirFile = Path.of(FILE_NAME);
        if (Files.isRegularFile(workingDirFile)) {
            return workingDirFile.toAbsolutePath();
        }
        return userSettingsFolder().resolve(FILE_NAME);
    }

    /** The per-user settings folder of this operating system. */
    public static Path userSettingsFolder() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        Path home = Path.of(System.getProperty("user.home"));
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            Path base = appData != null && !appData.isBlank() ? Path.of(appData) : home.resolve("AppData").resolve("Roaming");
            return base.resolve("JavaQuizApp");
        }
        if (os.contains("mac")) {
            return home.resolve("Library").resolve("Application Support").resolve("Java Quiz App");
        }
        String xdg = System.getenv("XDG_CONFIG_HOME");
        Path base = xdg != null && !xdg.isBlank() ? Path.of(xdg) : home.resolve(".config");
        return base.resolve("java-quiz-app");
    }

    /** Where the setup wizard suggests saving reports: a folder in Documents, or in the home folder. */
    public static Path suggestedReportsFolder() {
        Path home = Path.of(System.getProperty("user.home"));
        Path documents = home.resolve("Documents");
        return (Files.isDirectory(documents) ? documents : home).resolve("Java quiz reports");
    }
}
