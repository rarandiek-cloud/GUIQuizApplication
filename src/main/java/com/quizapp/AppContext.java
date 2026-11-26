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
import java.nio.file.Path;
import java.sql.SQLException;

/**
 * Holds the application's shared objects (database, DAOs, services)
 * and the currently logged-in user.
 */
public class AppContext {

    public static final Path REPORTS_DIR = Path.of("reports");

    private final AppArguments arguments;

    private DatabaseManager databaseManager;
    private UserDao userDao;
    private QuestionDao questionDao;
    private QuizResultDao quizResultDao;
    private AuthService authService;
    private final ReportExporter reportExporter = new TxtReportExporter();

    private User currentUser;

    public AppContext(AppArguments arguments) {
        this.arguments = arguments;
    }

    /**
     * Reads the DB config, connects, creates the tables and imports the questions.
     *
     * @throws IOException              if a config or question file cannot be read
     * @throws SQLException             if the database cannot be reached or updated
     * @throws IllegalArgumentException if the configuration contains invalid values
     */
    public void start() throws IOException, SQLException {
        DatabaseConfig config = DatabaseConfig.load(arguments.configFile());

        close();
        databaseManager = new DatabaseManager(config);
        databaseManager.connect();

        userDao = new UserDao(databaseManager);
        questionDao = new QuestionDao(databaseManager);
        quizResultDao = new QuizResultDao(databaseManager);
        authService = new AuthService(userDao);

        new QuestionImporter(databaseManager, questionDao).importQuestions(arguments.csvFile());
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
