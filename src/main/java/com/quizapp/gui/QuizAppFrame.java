package com.quizapp.gui;

import com.quizapp.AppContext;
import com.quizapp.AppSettings;
import com.quizapp.db.ConnectionCheck;
import com.quizapp.model.QuizResult;
import com.quizapp.service.QuizSession;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * The main application window. Screens are swapped with a {@link CardLayout}.
 */
public class QuizAppFrame extends JFrame {

    /** The shortest time the splash screen stays up, so a fast start doesn't just flicker. */
    private static final int MIN_SPLASH_MILLIS = 700;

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
     * Shows the setup wizard if there are no settings yet. Otherwise shows a splash screen while
     * it connects to the database, then the login screen. If connecting fails, the user may try
     * again, change the settings in the wizard, or exit.
     */
    public void start() {
        if (!context.hasSettings()) {
            openSetup();
            return;
        }
        connectWithSplash();
    }

    /** What went wrong while starting, and whether the settings file itself is the problem. */
    private record StartupProblem(String message, boolean settingsInvalid) {
    }

    /** Connects on a background thread, so the splash screen stays responsive meanwhile. */
    private void connectWithSplash() {
        SplashWindow splash = new SplashWindow();
        splash.setMessage("Starting…");
        splash.setVisible(true);
        long shownAt = System.currentTimeMillis();

        new SwingWorker<StartupProblem, String>() {
            @Override
            protected StartupProblem doInBackground() {
                return connectToDatabase(this::publish);
            }

            @Override
            protected void process(List<String> messages) {
                splash.setMessage(messages.get(messages.size() - 1));
            }

            @Override
            protected void done() {
                StartupProblem problem;
                try {
                    problem = get();
                } catch (InterruptedException | ExecutionException e) {
                    problem = new StartupProblem("Something unexpected went wrong.\n\nDetails: " + e, false);
                }
                StartupProblem result = problem;
                // Keep the splash up briefly even on a fast start, so it doesn't just flicker
                int remaining = (int) Math.max(0, MIN_SPLASH_MILLIS - (System.currentTimeMillis() - shownAt));
                Timer timer = new Timer(remaining, e -> {
                    splash.dispose();
                    if (result == null) {
                        setVisible(true);
                        showScreen(loginScreen);
                    } else {
                        handleStartupProblem(result);
                    }
                });
                timer.setRepeats(false);
                timer.start();
            }
        }.execute();
    }

    private void handleStartupProblem(StartupProblem problem) {
        System.err.println("[Startup] " + problem.message());
        // Trying again can't fix an invalid settings file, so then Change settings is the main action
        boolean invalid = problem.settingsInvalid();
        JButton changeSettings = invalid ? UiStyle.primaryButton("Change settings") : UiStyle.button("Change settings");
        JButton tryAgain = invalid ? UiStyle.button("Try again") : UiStyle.primaryButton("Try again");
        int choice = Dialogs.choose(null, "We couldn't start the app", problem.message(), JOptionPane.ERROR_MESSAGE,
                invalid ? 1 : 2, UiStyle.button("Exit"), changeSettings, tryAgain);
        if (choice == 2) {
            connectWithSplash();
        } else if (choice == 1) {
            openSetup();
        } else {
            exitApplication(false);
        }
    }

    /**
     * Runs on a background thread.
     *
     * @param status receives a short message before each stage
     * @return null if the app connected, otherwise what went wrong
     */
    private StartupProblem connectToDatabase(Consumer<String> status) {
        String message;
        boolean invalid = false;
        try {
            context.start(AppSettings.load(context.getSettingsFile()), status);
            return null;
        } catch (SQLException e) {
            message = ConnectionCheck.describe(e, context.settingsOrDefaults().database())
                    + " If the settings are wrong, choose Change settings.";
        } catch (IOException e) {
            message = "We couldn't read a file the app needs.\n\nDetails: " + e.getMessage();
        } catch (IllegalArgumentException e) {
            invalid = true;
            message = "The settings file isn't valid. Choose Change settings to fix it.\n\nDetails: "
                    + e.getMessage();
        }
        return new StartupProblem(message + "\n\nSettings file: " + context.getSettingsFile(), invalid);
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
