package com.quizapp.gui;

import com.quizapp.AppSettings;
import com.quizapp.db.ConnectionCheck;
import com.quizapp.db.DatabaseConfig;
import com.quizapp.gui.theme.PurrimerFonts;
import com.quizapp.gui.theme.PurrimerTheme;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.JTextComponent;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * The setup wizard, shown on the first start (when there is no settings file) and when the
 * saved settings don't work. Three steps: the database connection, the question bank and
 * reports folder, and a review. The settings are saved only once they have connected.
 */
public class SetupScreen extends BaseScreen {

    private static final String[] STEPS = {"Database", "Questions and reports", "Review"};
    private static final String[] STEP_SUBTITLES = {
            "Connect to your MySQL database",
            "Choose the questions and where reports go",
            "Check the settings, then save them"};

    private final JLabel subtitle = new JLabel();
    private final StepList stepList = new StepList();
    private final CardLayout pages = new CardLayout();
    private final JPanel pagePanel = UiStyle.transparent(pages);
    private int step;

    // Step 1: database
    private final JTextField host = new JTextField(8);
    private final JTextField port = new JTextField(8);
    private final JTextField user = new JTextField(8);
    private final JPasswordField password = new JPasswordField(8);
    private final JTextField database = new JTextField(8);
    private final JLabel portError = fieldError();
    private final JLabel databaseError = fieldError();
    private final JButton testButton = UiStyle.button("Test connection");
    private final Banner testBanner = new Banner();
    /** Increases with every edit, so a test that finishes after an edit is ignored. */
    private int testGeneration;
    private boolean testRunning;

    // Step 2: questions and reports
    private final JRadioButton builtInQuestions = new JRadioButton("Built-in question bank");
    private final JRadioButton ownQuestions = new JRadioButton("A CSV file of my own");
    private final JTextField questionFile = new JTextField(10);
    private final JButton chooseQuestionFile = UiStyle.button("Choose file");
    private final JLabel questionFileError = fieldError();
    private final JTextField reportsFolder = new JTextField(10);
    private final JButton chooseReportsFolder = UiStyle.button("Choose folder");
    private final JLabel reportsFolderError = fieldError();

    // Step 3: review
    private final JPanel reviewRows = UiStyle.transparent(new GridBagLayout());
    private final Banner finishBanner = new Banner();
    private boolean finishing;

    private final JButton exitButton = UiStyle.button("Exit");
    private final JButton backButton = UiStyle.button("Back");
    private final JButton nextButton = UiStyle.primaryButton("Next");

    public SetupScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.pageHeader(new JLabel("Set up the quiz app"), subtitle), BorderLayout.NORTH);

        pagePanel.add(UiStyle.scrollable(databasePage()), STEPS[0]);
        pagePanel.add(UiStyle.scrollable(filesPage()), STEPS[1]);
        pagePanel.add(UiStyle.scrollable(reviewPage()), STEPS[2]);

        JPanel inside = UiStyle.transparent(new BorderLayout());
        inside.add(stepList, BorderLayout.WEST);
        inside.add(pagePanel, BorderLayout.CENTER);
        CardPanel card = new CardPanel();
        card.setContent(inside, 0);

        JPanel center = UiStyle.transparent(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(8, UiStyle.GUTTER - 3, 0, UiStyle.GUTTER - 3));
        center.add(card);
        add(center, BorderLayout.CENTER);

        exitButton.addActionListener(e -> app.exitApplication(true));
        backButton.addActionListener(e -> goTo(step - 1));
        nextButton.addActionListener(e -> {
            if (step < STEPS.length - 1) {
                goTo(step + 1);
            } else {
                finish();
            }
        });
        add(UiStyle.footer(new JComponent[]{exitButton}, backButton, nextButton), BorderLayout.SOUTH);
    }

    @Override
    public String screenName() {
        return "setup";
    }

    @Override
    public void onShow() {
        goTo(0);
    }

    /** Fills the wizard with saved settings, or with the defaults on the first start. */
    void load(AppSettings settings) {
        DatabaseConfig db = settings.database();
        host.setText(db.getHost());
        port.setText(String.valueOf(db.getPort()));
        user.setText(db.getUser());
        password.setText(db.getPassword());
        database.setText(db.getDatabase());

        boolean own = settings.questionFile() != null;
        (own ? ownQuestions : builtInQuestions).setSelected(true);
        questionFile.setText(own ? settings.questionFile().toString() : "");
        reportsFolder.setText(settings.reportsDirOrDefault().toAbsolutePath().toString());

        testBanner.clear();
        finishBanner.clear();
        update();
    }

    // ---- Pages -----------------------------------------------------------------------------

    private JPanel databasePage() {
        JPanel form = page();
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        addField(form, c, 0, 0, "Host", host, null, 1);
        addField(form, c, 1, 0, "Port", port, portError, 1);
        addField(form, c, 0, 2, "User name", user, null, 1);
        addField(form, c, 1, 2, "Password", password, null, 1);
        addField(form, c, 0, 4, "Database name", database, databaseError, 1);

        // Test connection sits beside the database name, lined up with its field
        testButton.addActionListener(e -> testConnection());
        c.gridx = 1;
        c.gridy = 5;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(-2, 10, 0, 0);
        form.add(testButton, c);

        JLabel caption = UiStyle.label("We create the database if it doesn't exist yet.",
                PurrimerFonts.bodySmall(), "muted");
        c.gridx = 0;
        c.gridy = 6;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 0, 0, 0);
        form.add(caption, c);

        c.gridy = 7;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(8, 0, 0, 0);
        form.add(testBanner, c);

        for (JTextComponent field : new JTextComponent[]{host, port, user, password, database}) {
            onEdit(field, () -> {
                testGeneration++;
                testBanner.clear();
                update();
            });
        }
        return pushUp(form, 8);
    }

    private JPanel filesPage() {
        JPanel form = page();
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        c.gridy = 0;
        form.add(UiStyle.label("Questions", PurrimerFonts.titleSmall(), null), c);

        ButtonGroup group = new ButtonGroup();
        group.add(builtInQuestions);
        group.add(ownQuestions);
        builtInQuestions.setOpaque(false);
        ownQuestions.setOpaque(false);
        builtInQuestions.addActionListener(e -> update());
        ownQuestions.addActionListener(e -> update());

        c.gridy = 1;
        c.insets = new Insets(8, -2, 0, 0);
        form.add(builtInQuestions, c);
        c.gridy = 2;
        c.insets = new Insets(0, 26, 0, 0);
        form.add(UiStyle.label("50 questions in five topics, included in the app.",
                PurrimerFonts.bodySmall(), "muted"), c);
        c.gridy = 3;
        c.insets = new Insets(8, -2, 0, 0);
        form.add(ownQuestions, c);

        chooseQuestionFile.addActionListener(e -> chooseFile(questionFile, false));
        c.gridy = 4;
        c.insets = new Insets(6, 26, 0, 0);
        form.add(pathRow(questionFile, chooseQuestionFile), c);
        c.gridy = 5;
        c.insets = new Insets(4, 26, 0, 0);
        form.add(questionFileError, c);

        c.gridy = 6;
        c.insets = new Insets(24, 0, 0, 0);
        form.add(UiStyle.label("Reports", PurrimerFonts.titleSmall(), null), c);
        JLabel reportsLabel = UiStyle.label("Save exported reports in", PurrimerFonts.bodyMediumStrong(), null);
        reportsLabel.setLabelFor(reportsFolder);
        c.gridy = 7;
        c.insets = new Insets(8, 0, 6, 0);
        form.add(reportsLabel, c);

        chooseReportsFolder.addActionListener(e -> chooseFile(reportsFolder, true));
        c.gridy = 8;
        c.insets = new Insets(0, 0, 0, 0);
        form.add(pathRow(reportsFolder, chooseReportsFolder), c);
        c.gridy = 9;
        c.insets = new Insets(4, 0, 0, 0);
        form.add(reportsFolderError, c);
        c.gridy = 10;
        form.add(UiStyle.label("We create the folder if it doesn't exist yet.",
                PurrimerFonts.bodySmall(), "muted"), c);

        onEdit(questionFile, this::update);
        onEdit(reportsFolder, this::update);
        return pushUp(form, 11);
    }

    private JPanel reviewPage() {
        JPanel form = page();
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        c.gridy = 0;
        form.add(reviewRows, c);

        c.gridy = 1;
        c.insets = new Insets(16, 0, 0, 0);
        form.add(UiStyle.wrappingText("We save these settings in the settings file above. The database password "
                + "is stored there as plain text, so only use this on a computer you trust.", PurrimerFonts.bodyMedium()), c);

        c.gridy = 2;
        c.insets = new Insets(16, 0, 0, 0);
        form.add(finishBanner, c);
        return pushUp(form, 3);
    }

    private void fillReview() {
        AppSettings s = collect();
        reviewRows.removeAll();
        String[][] rows = {
                {"Server", s.database().getHost() + ":" + s.database().getPort()},
                {"Database", s.database().getDatabase()},
                {"User name", s.database().getUser()},
                {"Questions", s.questionFile() == null ? "Built-in question bank" : s.questionFile().toString()},
                {"Reports", s.reportsDir().toString()},
                {"Settings file", context().getSettingsFile().toString()}};

        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTHWEST;
        for (int i = 0; i < rows.length; i++) {
            c.gridy = i;
            c.insets = new Insets(i == 0 ? 0 : 10, 0, 0, 16);
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            reviewRows.add(UiStyle.label(rows[i][0], PurrimerFonts.bodyMedium(), "muted"), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(i == 0 ? 0 : 10, 0, 0, 0);
            JTextArea value = UiStyle.wrappingText(rows[i][1], PurrimerFonts.bodyMediumStrong());
            reviewRows.add(value, c);
        }
        reviewRows.revalidate();
        reviewRows.repaint();
    }

    // ---- Navigation and validation ---------------------------------------------------------

    private void goTo(int newStep) {
        step = Math.max(0, Math.min(STEPS.length - 1, newStep));
        if (step == STEPS.length - 1) {
            fillReview();
            finishBanner.clear();
        }
        pages.show(pagePanel, STEPS[step]);
        subtitle.setText("Step " + (step + 1) + " of " + STEPS.length + " · " + STEP_SUBTITLES[step]);
        stepList.repaint();
        update();
        // Focus the page's first control (Next may be disabled until the page is complete)
        if (step == 0) {
            host.requestFocusInWindow();
        } else if (step == 1) {
            (ownQuestions.isSelected() ? ownQuestions : builtInQuestions).requestFocusInWindow();
        } else {
            nextButton.requestFocusInWindow();
        }
    }

    /** Refreshes field messages and which buttons can be used. */
    private void update() {
        boolean portOk = parsePort() != null;
        boolean databaseOk = DatabaseConfig.isValidDatabaseName(database.getText().trim());
        showError(portError, !port.getText().isBlank() && !portOk, "Use a number from 1 to 65535.");
        showError(databaseError, !database.getText().isBlank() && !databaseOk,
                "Use letters, digits and underscores only.");

        boolean own = ownQuestions.isSelected();
        questionFile.setEnabled(own);
        chooseQuestionFile.setEnabled(own);
        Path csv = parsePath(questionFile.getText());
        showError(questionFileError, own && !questionFile.getText().isBlank()
                && (csv == null || !Files.isRegularFile(csv)), "We can't find that file.");
        Path reports = parsePath(reportsFolder.getText());
        showError(reportsFolderError, !reportsFolder.getText().isBlank()
                && (reports == null || (Files.exists(reports) && !Files.isDirectory(reports))),
                "That's a file, not a folder. Choose a folder.");

        testButton.setEnabled(isDatabaseComplete() && !testRunning);
        backButton.setVisible(step > 0);
        backButton.setEnabled(!finishing);
        exitButton.setEnabled(!finishing);
        nextButton.setText(finishing ? "Starting…" : step == STEPS.length - 1 ? "Save and start" : "Next");
        nextButton.setEnabled(!finishing && isComplete(step));
    }

    private boolean isComplete(int page) {
        return switch (page) {
            case 0 -> isDatabaseComplete();
            case 1 -> isFilesComplete();
            default -> isDatabaseComplete() && isFilesComplete();
        };
    }

    private boolean isDatabaseComplete() {
        return !host.getText().isBlank() && parsePort() != null && !user.getText().isBlank()
                && DatabaseConfig.isValidDatabaseName(database.getText().trim());
    }

    private boolean isFilesComplete() {
        if (ownQuestions.isSelected()) {
            Path csv = parsePath(questionFile.getText());
            if (csv == null || !Files.isRegularFile(csv)) {
                return false;
            }
        }
        Path reports = parsePath(reportsFolder.getText());
        return reports != null && !(Files.exists(reports) && !Files.isDirectory(reports));
    }

    private Integer parsePort() {
        try {
            int value = Integer.parseInt(port.getText().trim());
            return DatabaseConfig.isValidPort(value) ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Path parsePath(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Path.of(text.trim());
        } catch (InvalidPathException e) {
            return null;
        }
    }

    /** Call only when the database page is complete. */
    private DatabaseConfig databaseConfig() {
        return new DatabaseConfig(host.getText().trim(), parsePort(), database.getText().trim(),
                user.getText().trim(), new String(password.getPassword()));
    }

    /** Call only when every page is complete. */
    private AppSettings collect() {
        Path csv = ownQuestions.isSelected() ? parsePath(questionFile.getText()).toAbsolutePath() : null;
        return new AppSettings(databaseConfig(), csv, parsePath(reportsFolder.getText()).toAbsolutePath());
    }

    // ---- Actions ---------------------------------------------------------------------------

    /** Checks the connection on a background thread; changes nothing on the server. */
    private void testConnection() {
        DatabaseConfig config = databaseConfig();
        int generation = ++testGeneration;
        testRunning = true;
        testButton.setText("Testing…");
        testBanner.show(Banner.Kind.INFO, "Testing the connection",
                "We're contacting MySQL at " + config.getHost() + ":" + config.getPort() + ".");
        update();

        new SwingWorker<ConnectionCheck.Result, Void>() {
            @Override
            protected ConnectionCheck.Result doInBackground() throws SQLException {
                return ConnectionCheck.run(config);
            }

            @Override
            protected void done() {
                testRunning = false;
                testButton.setText("Test connection");
                update();
                if (generation != testGeneration) {
                    return; // the settings changed while we were testing
                }
                try {
                    ConnectionCheck.Result result = get();
                    testBanner.show(Banner.Kind.SUCCESS, "Connected",
                            "MySQL " + result.serverVersion() + " is running at " + config.getHost() + ":"
                                    + config.getPort() + ". " + (result.databaseExists()
                                    ? "The database " + config.getDatabase() + " is ready."
                                    : "We'll create the database " + config.getDatabase() + " when you finish."));
                } catch (ExecutionException e) {
                    testBanner.show(Banner.Kind.CRITICAL, "Couldn't connect", describe(e.getCause(), config));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    /** Connects with the new settings, and saves them only if that works. */
    private void finish() {
        AppSettings settings = collect();
        finishing = true;
        finishBanner.show(Banner.Kind.INFO, "Starting",
                "We're connecting to MySQL, setting up the database and loading the questions.");
        update();

        new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws IOException, SQLException {
                context().start(settings, this::publish);
                publish("Saving your settings…");
                context().saveSettings(settings);
                return null;
            }

            @Override
            protected void process(List<String> messages) {
                finishBanner.show(Banner.Kind.INFO, "Starting", messages.get(messages.size() - 1));
            }

            @Override
            protected void done() {
                finishing = false;
                update();
                try {
                    get();
                    finishBanner.clear();
                    app.setupFinished();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    String title = cause instanceof SQLException ? "Couldn't connect" : "Couldn't finish setting up";
                    finishBanner.show(Banner.Kind.CRITICAL, title, describe(cause, settings.database())
                            + " Go back to change the settings, or try again.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private static String describe(Throwable error, DatabaseConfig config) {
        if (error instanceof SQLException sql) {
            return ConnectionCheck.describe(sql, config);
        }
        if (error instanceof IOException) {
            return "We couldn't read or write a file: " + error.getMessage();
        }
        return "Something unexpected went wrong: " + error;
    }

    private void chooseFile(JTextField target, boolean folder) {
        JFileChooser chooser = new JFileChooser();
        Path current = parsePath(target.getText());
        if (current != null) {
            File file = current.toFile();
            if (folder || file.isDirectory()) {
                chooser.setCurrentDirectory(file.exists() ? file : file.getParentFile());
            } else {
                chooser.setSelectedFile(file);
            }
        }
        if (folder) {
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            chooser.setDialogTitle("Choose the reports folder");
        } else {
            chooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
            chooser.setDialogTitle("Choose the question bank");
        }
        if (chooser.showDialog(this, "Choose") == JFileChooser.APPROVE_OPTION) {
            target.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    // ---- Small helpers ---------------------------------------------------------------------

    private static JPanel page() {
        JPanel form = UiStyle.transparent(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        return form;
    }

    /** Adds a filler row so the page's content stays at the top. */
    private static JPanel pushUp(JPanel form, int row) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.weighty = 1;
        form.add(UiStyle.transparent(null), c);
        return form;
    }

    /** A label above its field, with an optional error line below. */
    private static void addField(JPanel form, GridBagConstraints c, int column, int row, String label,
                                 JComponent field, JLabel error, double weight) {
        JLabel title = UiStyle.label(label, PurrimerFonts.bodyMediumStrong(), null);
        title.setLabelFor(field);
        c.gridx = column;
        c.gridy = row;
        c.gridwidth = 1;
        c.weightx = weight;
        c.insets = new Insets(row == 0 ? 0 : 8, column == 0 ? 0 : 12, 6, 0);
        form.add(title, c);

        JPanel holder = UiStyle.transparent(new BorderLayout(0, 4));
        holder.add(field, BorderLayout.NORTH);
        if (error != null) {
            holder.add(error, BorderLayout.CENTER);
        }
        c.gridy = row + 1;
        c.insets = new Insets(0, column == 0 ? 0 : 12, 0, 0);
        form.add(holder, c);
    }

    private static JPanel pathRow(JTextField field, JButton button) {
        JPanel row = UiStyle.transparent(new BorderLayout(8, 0));
        row.add(field, BorderLayout.CENTER);
        row.add(button, BorderLayout.EAST);
        return row;
    }

    private static JLabel fieldError() {
        JLabel label = UiStyle.label(" ", PurrimerFonts.bodySmall(), "danger");
        label.setVisible(false);
        return label;
    }

    private static void showError(JLabel label, boolean show, String message) {
        label.setText(message);
        if (label.isVisible() != show) {
            label.setVisible(show);
            label.revalidate();
        }
    }

    private static void onEdit(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    /**
     * The wizard's step list, on {@code bgColor-muted}: done steps show a check on
     * {@code bgColor-success-muted}; the current step lifts onto {@code bgColor-default}
     * with its number on {@code bgColor-accent-emphasis}.
     */
    private final class StepList extends JComponent {

        private static final int ROW = 40;
        private static final int PAD = 12;
        private static final int CIRCLE = 22;

        StepList() {
            setPreferredSize(new Dimension(212, PAD * 2 + ROW * STEPS.length));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(PurrimerTheme.color("bgColor-muted"));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(PurrimerTheme.color("borderColor-default"));
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());

                Font numberFont = PurrimerFonts.bodyMediumStrong().deriveFont(12f);
                for (int i = 0; i < STEPS.length; i++) {
                    int y = PAD + i * ROW;
                    boolean current = i == step;
                    boolean done = i < step;

                    if (current) {
                        g2.setColor(PurrimerTheme.color("bgColor-default"));
                        g2.fill(new RoundRectangle2D.Float(8, y + 2, getWidth() - 17, ROW - 4, 20, 20));
                        g2.setColor(PurrimerTheme.color("borderColor-default"));
                        g2.draw(new RoundRectangle2D.Float(8.5f, y + 2.5f, getWidth() - 18, ROW - 5, 20, 20));
                    }

                    int cx = 20;
                    int cy = y + (ROW - CIRCLE) / 2;
                    Ellipse2D circle = new Ellipse2D.Float(cx, cy, CIRCLE, CIRCLE);
                    if (done) {
                        g2.setColor(PurrimerTheme.color("bgColor-success-muted"));
                        g2.fill(circle);
                        g2.setColor(PurrimerTheme.color("fgColor-success"));
                        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        Path2D check = new Path2D.Float();
                        check.moveTo(cx + 6.5, cy + 11.5);
                        check.lineTo(cx + 9.5, cy + 14.5);
                        check.lineTo(cx + 15.5, cy + 8);
                        g2.draw(check);
                    } else {
                        if (current) {
                            g2.setColor(PurrimerTheme.color("bgColor-accent-emphasis"));
                            g2.fill(circle);
                            g2.setColor(PurrimerTheme.color("fgColor-onEmphasis"));
                        } else {
                            g2.setColor(PurrimerTheme.color("control-borderColor-rest"));
                            g2.setStroke(new BasicStroke(1f));
                            g2.draw(new Ellipse2D.Float(cx + 0.5f, cy + 0.5f, CIRCLE - 1, CIRCLE - 1));
                            g2.setColor(PurrimerTheme.color("fgColor-muted"));
                        }
                        g2.setFont(numberFont);
                        FontMetrics fm = g2.getFontMetrics();
                        String number = String.valueOf(i + 1);
                        g2.drawString(number, cx + (CIRCLE - fm.stringWidth(number)) / 2f,
                                cy + (CIRCLE - fm.getHeight()) / 2f + fm.getAscent());
                    }

                    g2.setFont(current ? PurrimerFonts.bodyMediumStrong() : PurrimerFonts.bodyMedium());
                    g2.setColor(PurrimerTheme.color(current || done ? "fgColor-default" : "fgColor-muted"));
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(STEPS[i], cx + CIRCLE + 12, y + (ROW - fm.getHeight()) / 2f + fm.getAscent());
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
