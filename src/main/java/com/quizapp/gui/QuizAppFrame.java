package com.quizapp.gui;

import com.quizapp.AppContext;
import com.quizapp.db.ConnectionCheck;
import com.quizapp.model.QuizResult;
import com.quizapp.service.QuizSession;

import javax.swing.JButton;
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
    private final SetupScreen setupScreen;
    /** Set by connectToDatabase(): whether the last failure was an invalid settings file. */
    private boolean settingsInvalid;

    public QuizAppFrame(AppContext context) {
        super("Java quiz application");
        this.context = context;

        loginScreen = addScreen(new LoginScreen(this));
        mainMenuScreen = addScreen(new MainMenuScreen(this));
        quizScreen = addScreen(new QuizScreen(this));
        resultScreen = addScreen(new ResultScreen(this));
        historyScreen = addScreen(new HistoryScreen(this));
        setupScreen = addScreen(new SetupScreen(this));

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
     * Shows the setup wizard if there are no settings yet. Otherwise connects to the database
     * and shows the login screen; if that fails, the user may try again, change the settings
     * in the wizard, or exit.
     */
    public void start() {
        if (!context.hasSettings()) {
            openSetup();
            return;
        }
        while (true) {
            String problem = connectToDatabase();
            if (problem == null) {
                setVisible(true);
                showScreen(loginScreen);
                return;
            }
            System.err.println("[Startup] " + problem);
            // Trying again can't fix an invalid settings file, so then Change settings is the main action
            JButton changeSettings = settingsInvalid
                    ? UiStyle.primaryButton("Change settings") : UiStyle.button("Change settings");
            JButton tryAgain = settingsInvalid ? UiStyle.button("Try again") : UiStyle.primaryButton("Try again");
            int choice = Dialogs.choose(null, "We couldn't start the app", problem, JOptionPane.ERROR_MESSAGE,
                    settingsInvalid ? 1 : 2, UiStyle.button("Exit"), changeSettings, tryAgain);
            if (choice == 1) {
                openSetup();
                return;
            }
            if (choice != 2) {
                exitApplication(false);
                return;
            }
        }
    }

    /** @return null if the app connected, otherwise what went wrong */
    private String connectToDatabase() {
        String problem;
        settingsInvalid = false;
        try {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            context.start();
            return null;
        } catch (SQLException e) {
            problem = ConnectionCheck.describe(e, context.settingsOrDefaults().database())
                    + " If the settings are wrong, choose Change settings.";
        } catch (IOException e) {
            problem = "We couldn't read a file the app needs.\n\nDetails: " + e.getMessage();
        } catch (IllegalArgumentException e) {
            settingsInvalid = true;
            problem = "The settings file isn't valid. Choose Change settings to fix it.\n\nDetails: "
                    + e.getMessage();
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
        return problem + "\n\nSettings file: " + context.getSettingsFile();
    }

    /** Opens the setup wizard, filled in with the saved settings or the defaults. */
    void openSetup() {
        setupScreen.load(context.settingsOrDefaults());
        setVisible(true);
        showScreen(setupScreen);
    }

    /** Called by the setup wizard once it has connected and saved the settings. */
    void setupFinished() {
        showScreen(loginScreen);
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
