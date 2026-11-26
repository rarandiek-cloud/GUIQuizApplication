package com.quizapp;

import com.quizapp.dao.QuestionDao;
import com.quizapp.dao.QuizResultDao;
import com.quizapp.dao.UserDao;
import com.quizapp.db.DatabaseConfig;
import com.quizapp.db.DatabaseManager;
import com.quizapp.model.User;
import com.quizapp.service.AuthService;
import com.quizapp.service.QuestionImporter;
import com.quizapp.service.ReportExporter;
import com.quizapp.service.TxtReportExporter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.function.Consumer;

/**
 * Holds the application's shared objects (database, DAOs, services)
 * and the currently logged-in user.
 */
public class AppContext {

    private final AppArguments arguments;
    private final Path settingsFile;
    private AppSettings settings;

    private DatabaseManager databaseManager;
    private UserDao userDao;
    private QuestionDao questionDao;
    private QuizResultDao quizResultDao;
    private AuthService authService;
    private final ReportExporter reportExporter = new TxtReportExporter();

    private User currentUser;

    public AppContext(AppArguments arguments) {
        this.arguments = arguments;
        this.settingsFile = SettingsLocation.resolve(arguments.configFile());
    }

    /** The settings file this run uses (it may not exist yet). */
    public Path getSettingsFile() {
        return settingsFile;
    }

    /** @return true if the settings file exists, so the setup wizard isn't needed */
    public boolean hasSettings() {
        return Files.isRegularFile(settingsFile);
    }

    /**
     * The saved settings, or the wizard's defaults if there are none or they can't be read.
     * Used to fill in the setup wizard.
     */
    public AppSettings settingsOrDefaults() {
        if (hasSettings()) {
            try {
                return AppSettings.load(settingsFile);
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("[Settings] Could not read " + settingsFile + ": " + e.getMessage());
            }
        }
        return AppSettings.defaults();
    }

    /** Saves new settings; the next {@link #start()} uses them. */
    public void saveSettings(AppSettings newSettings) throws IOException {
        newSettings.save(settingsFile);
    }

    /**
     * Reads the settings, connects, creates the tables and imports the questions.
     * The question bank given with {@code --csv} wins over the one in the settings.
     *
     * @throws IOException              if a config or question file cannot be read
     * @throws SQLException             if the database cannot be reached or updated
     * @throws IllegalArgumentException if the configuration contains invalid values
     */
    public void start() throws IOException, SQLException {
        start(AppSettings.load(settingsFile));
    }

    /**
     * Connects with the given settings instead of the saved ones. The setup wizard uses this to
     * check its settings before saving them.
     */
    public void start(AppSettings newSettings) throws IOException, SQLException {
        start(newSettings, null);
    }

    /**
     * Like {@link #start(AppSettings)}, reporting each stage ("Connecting to MySQL at …") to
     * {@code status} so a splash screen or the setup wizard can show it.
     *
     * @param status receives a short message before each stage, or null
     */
    public void start(AppSettings newSettings, Consumer<String> status) throws IOException, SQLException {
        settings = newSettings;
        DatabaseConfig config = settings.database();
        report(status, "Connecting to MySQL at " + config.getHost() + ":" + config.getPort() + "…");

        close();
        databaseManager = new DatabaseManager(config);
        databaseManager.connect();

        userDao = new UserDao(databaseManager);
        questionDao = new QuestionDao(databaseManager);
        quizResultDao = new QuizResultDao(databaseManager);
        authService = new AuthService(userDao);

        report(status, "Loading the questions…");
        new QuestionImporter(databaseManager, questionDao).importQuestions(
                arguments.csvFile() != null ? arguments.csvFile() : settings.questionFileOrDefault());
    }

    private static void report(Consumer<String> status, String message) {
        if (status != null) {
            status.accept(message);
        }
    }

    /** Closes the database connection. */
    public void close() {
        if (databaseManager != null) {
            databaseManager.close();
        }
    }

    public UserDao getUserDao() {
        return userDao;
    }

    public QuestionDao getQuestionDao() {
        return questionDao;
    }

    public QuizResultDao getQuizResultDao() {
        return quizResultDao;
    }

    public AuthService getAuthService() {
        return authService;
    }

    /** Where exported reports go. */
    public Path getReportsDir() {
        return settings != null ? settings.reportsDirOrDefault() : AppSettings.defaults().reportsDirOrDefault();
    }

    public ReportExporter getReportExporter() {
        return reportExporter;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
}
