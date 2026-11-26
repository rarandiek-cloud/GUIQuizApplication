package com.quizapp.gui;

import com.quizapp.AppContext;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Base class of every screen shown in the main window.
 * Provides dialogs and a central place that turns exceptions into
 * readable error messages, so the application never crashes on an error.
 */
public abstract class BaseScreen extends JPanel {

    protected final QuizAppFrame app;

    protected BaseScreen(QuizAppFrame app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(UiStyle.BACKGROUND);
    }

    /** @return the unique card name of this screen */
    public abstract String screenName();

    /** Called every time the screen becomes visible, to refresh its content. */
    public abstract void onShow();

    protected AppContext context() {
        return app.getContext();
    }

    /** Work that may fail with a database or file error. */
    @FunctionalInterface
    protected interface Task<T> {
        T run() throws SQLException, IOException;
    }

    /** Work without a result that may fail with a database or file error. */
    @FunctionalInterface
    protected interface Action {
        void run() throws SQLException, IOException;
    }

    /**
     * Runs a task and shows an error dialog if it fails.
     *
     * @param what short description used in the error message, e.g. "Loading questions"
     * @return the task's result, or empty if it failed
     */
    protected <T> Optional<T> callSafely(String what, Task<T> task) {
        try {
            return Optional.ofNullable(task.run());
        } catch (SQLException e) {
            showError("Database error", what + " failed.\n\n" + e.getMessage()
                    + "\n\nPlease check that the MySQL server is running.");
        } catch (FileNotFoundException e) {
            showError("File not found", what + " failed.\n\n" + e.getMessage());
        } catch (IOException e) {
            showError("File error", what + " failed.\n\n" + e.getMessage());
        } catch (IllegalArgumentException e) {
            showError("Invalid input", e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            showError("Unexpected error", what + " failed.\n\n" + e);
        }
        return Optional.empty();
    }

    /**
     * Runs an action and shows an error dialog if it fails.
     *
     * @return true if the action succeeded
     */
    protected boolean runSafely(String what, Action action) {
        return callSafely(what, () -> {
            action.run();
            return Boolean.TRUE;
        }).isPresent();
    }

    protected void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    protected void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    protected boolean confirm(String title, String message) {
        return JOptionPane.showConfirmDialog(this, message, title, JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }
}
