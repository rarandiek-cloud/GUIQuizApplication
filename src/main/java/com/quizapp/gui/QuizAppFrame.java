package com.quizapp.gui;

import com.quizapp.AppContext;
import com.quizapp.model.QuizResult;
import com.quizapp.service.QuizSession;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * The main application window. Screens are swapped with a {@link CardLayout}.
 */
public class QuizAppFrame extends JFrame {

    private final AppContext context;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final Map<String, BaseScreen> screens = new HashMap<>();

    private final LoginScreen loginScreen;
    private final MainMenuScreen mainMenuScreen;
    private final QuizScreen quizScreen;
    private final ResultScreen resultScreen;
    private final HistoryScreen historyScreen;

    public QuizAppFrame(AppContext context) {
        super("Java quiz application");
        this.context = context;

        loginScreen = addScreen(new LoginScreen(this));
        mainMenuScreen = addScreen(new MainMenuScreen(this));
        quizScreen = addScreen(new QuizScreen(this));
        resultScreen = addScreen(new ResultScreen(this));
        historyScreen = addScreen(new HistoryScreen(this));

        setContentPane(root);
        setMinimumSize(new Dimension(760, 560));
        setSize(860, 620);
        setLocationRelativeTo(null);

        // Always close the database connection, even when the window's X button is used
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication(false);
            }
        });
    }

    private <S extends BaseScreen> S addScreen(S screen) {
        screens.put(screen.screenName(), screen);
        root.add(screen, screen.screenName());
        return screen;
    }

    /**
     * Connects to the database and shows the login screen.
     * If the connection fails the user may retry or exit.
     */
    public void start() {
        if (connectToDatabase()) {
            setVisible(true);
            showScreen(loginScreen);
        } else {
            exitApplication(false);
        }
    }

    private boolean connectToDatabase() {
        while (true) {
            String problem;
            try {
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                context.start();
                return true;
            } catch (SQLException e) {
                problem = "We couldn't connect to the MySQL database. Check that MySQL is running "
                        + "and that db.properties has the right settings, then try again.\n\nDetails: " + e.getMessage();
            } catch (IOException e) {
                problem = "We couldn't read a file the app needs.\n\nDetails: " + e.getMessage();
            } catch (IllegalArgumentException e) {
                problem = "The configuration isn't valid. Fix db.properties, then try again.\n\nDetails: "
                        + e.getMessage();
            } finally {
                setCursor(Cursor.getDefaultCursor());
            }

            System.err.println("[Startup] " + problem);
            int choice = Dialogs.choose(null, "We couldn't start the app", problem, JOptionPane.ERROR_MESSAGE,
                    1, UiStyle.button("Exit"), UiStyle.primaryButton("Try again"));
            if (choice != 1) {
                return false;
            }
        }
    }

    public AppContext getContext() {
        return context;
    }

    void showScreen(BaseScreen screen) {
        screen.onShow();
        cards.show(root, screen.screenName());
    }

    void showLogin() {
        context.setCurrentUser(null);
        showScreen(loginScreen);
    }

    void showMainMenu() {
        showScreen(mainMenuScreen);
    }

    void showHistory() {
        showScreen(historyScreen);
    }

    void startQuiz(QuizSession session) {
        quizScreen.setSession(session);
        showScreen(quizScreen);
    }

    void showResult(QuizResult result) {
        resultScreen.setResult(result);
        showScreen(resultScreen);
    }

    /**
     * Closes the database connection and ends the program.
     *
     * @param askFirst whether to ask the user for confirmation
     */
    void exitApplication(boolean askFirst) {
        if (askFirst && !Dialogs.confirm(this, "Exit the app?",
                "We'll close the database connection and quit.", "Cancel", "Exit", false)) {
            return;
        }
        try {
            context.close();
        } finally {
            dispose();
            System.exit(0);
        }
    }
}
