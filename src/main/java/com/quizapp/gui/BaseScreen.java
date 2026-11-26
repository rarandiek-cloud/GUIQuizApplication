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
            showError("We couldn't reach the database", what + " didn't finish. "
                    + "Check that the MySQL server is running, then try again.\n\nDetails: " + e.getMessage());
        } catch (FileNotFoundException e) {
            showError("We couldn't find a file", what + " didn't finish because a file is missing.\n\n"
                    + "Details: " + e.getMessage());
        } catch (IOException e) {
            showError("We couldn't use a file", what + " didn't finish. "
                    + "Check that the file isn't open in another program, then try again.\n\nDetails: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            showError("Check what you entered", e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            showError("Something went wrong", what + " didn't finish because of an unexpected problem. "
                    + "Try again; if it keeps happening, restart the app.\n\nDetails: " + e);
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

    /**
     * Asks a question whose buttons name the outcome, e.g. "Keep answering" and "Submit anyway".
     *
     * @param destructive whether the accepting action loses something (it gets the danger style)
     * @return true if the accepting button was pressed
     */
    protected boolean confirm(String title, String message, String cancelLabel, String acceptLabel,
                              boolean destructive) {
        return Dialogs.confirm(this, title, message, cancelLabel, acceptLabel, destructive);
    }
}
