package com.quizapp.gui;

import com.formdev.flatlaf.FlatClientProperties;
import com.quizapp.gui.theme.PurrimerFonts;
import com.quizapp.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.Optional;

/**
 * Login and user registration screen.
 */
public class LoginScreen extends BaseScreen {

    private static final int FIELD_COLUMNS = 24;

    /** Sized to the selected tab, so the card is only as tall as the form it shows. */
    private final JTabbedPane tabs = new JTabbedPane() {
        @Override
        public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            Component selected = getSelectedComponent();
            if (selected == null) {
                return size;
            }
            int tallest = 0;
            for (Component tab : getComponents()) {
                tallest = Math.max(tallest, tab.getPreferredSize().height);
            }
            return new Dimension(size.width, size.height - tallest + selected.getPreferredSize().height);
        }
    };

    private final JTextField loginUsername = new JTextField(FIELD_COLUMNS);
    private final JPasswordField loginPassword = new JPasswordField(FIELD_COLUMNS);

    private final JTextField regName = new JTextField(FIELD_COLUMNS);
    private final JTextField regUsername = new JTextField(FIELD_COLUMNS);
    private final JPasswordField regPassword = new JPasswordField(FIELD_COLUMNS);
    private final JPasswordField regConfirm = new JPasswordField(FIELD_COLUMNS);

    public LoginScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.pageHeader(new JLabel("Java quiz application"),
                new JLabel("Log in or create an account to start a quiz")), BorderLayout.NORTH);

        tabs.addTab("Log in", buildLoginForm());
        tabs.addTab("Register", buildRegisterForm());
        tabs.addChangeListener(e -> tabs.revalidate());

        // Purrimer's Tabs are one box: the tab strip and its panel inside a card
        tabs.setOpaque(false);
        tabs.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_AREA_INSETS, new Insets(8, 8, 0, 8));
        CardPanel card = new CardPanel();
        card.setContent(tabs, 0);

        // Centred horizontally near the top; FlowLayout keeps the form at its preferred size.
        // On a short window the area scrolls instead of squeezing the form.
        JPanel center = UiStyle.transparent(new FlowLayout(FlowLayout.CENTER, 0, 0));
        center.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        center.add(card);
        add(UiStyle.scrollable(center), BorderLayout.CENTER);
    }

    @Override
    public String screenName() {
        return "login";
    }

    @Override
    public void onShow() {
        loginPassword.setText("");
        clearRegisterForm();
        tabs.setSelectedIndex(0);
        loginUsername.requestFocusInWindow();
    }

    private JPanel buildLoginForm() {
        JButton loginButton = UiStyle.primaryButton("Log in");
        loginButton.addActionListener(e -> login());
        loginPassword.addActionListener(e -> login());   // Enter key
        loginUsername.addActionListener(e -> loginPassword.requestFocusInWindow());

        return form(
                new String[]{"Username", "Password"},
                new JComponent[]{loginUsername, loginPassword},
                loginButton);
    }

    private JPanel buildRegisterForm() {
        JButton registerButton = UiStyle.primaryButton("Create account");
        registerButton.addActionListener(e -> register());
        regConfirm.addActionListener(e -> register());

        return form(
                new String[]{"Full name", "Username", "Password", "Confirm password"},
                new JComponent[]{regName, regUsername, regPassword, regConfirm},
                registerButton);
    }

    /** Labels above their fields, then the form's button on the right. */
    private static JPanel form(String[] labels, JComponent[] fields, JButton submit) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 20, 24));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        int row = 0;
        for (int i = 0; i < labels.length; i++) {
            JLabel label = UiStyle.label(labels[i], PurrimerFonts.bodyMediumStrong(), null);
            label.setLabelFor(fields[i]);

            c.gridy = row++;
            c.insets = new Insets(i == 0 ? 0 : 12, 0, 6, 0);
            panel.add(label, c);

            c.gridy = row++;
            c.insets = new Insets(0, 0, 0, 0);
            panel.add(fields[i], c);
        }

        // The button row takes any extra height, so a shorter form stays at the top of its tab
        c.gridy = row;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.NORTHEAST;
        c.weighty = 1;
        c.insets = new Insets(20, 0, 0, 0);
        panel.add(submit, c);
        return panel;
    }

    private void login() {
        String username = loginUsername.getText();
        char[] passwordChars = loginPassword.getPassword();
        String password = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        Optional<Optional<User>> outcome = callSafely("Logging in",
                () -> context().getAuthService().login(username, password));

        outcome.ifPresent(user -> {
            if (user.isPresent()) {
                context().setCurrentUser(user.get());
                app.showMainMenu();
            } else {
                showError("We couldn't log you in",
                        "That username and password don't match. Check them and try again.");
                loginPassword.setText("");
                loginPassword.requestFocusInWindow();
            }
        });
    }

    private void register() {
        String password = new String(regPassword.getPassword());
        String confirm = new String(regConfirm.getPassword());

        if (!password.equals(confirm)) {
            showError("Check what you entered", "The two passwords don't match. Type them again.");
            return;
        }

        callSafely("Creating your account",
                () -> context().getAuthService().register(regName.getText(), regUsername.getText(), password))
                .ifPresent(user -> {
                    showInfo("Account created",
                            "We created an account for " + user.getName() + ". You can log in now.");
                    clearRegisterForm();
                    loginUsername.setText(user.getUsername());
                    loginPassword.setText("");
                    tabs.setSelectedIndex(0);
                    loginPassword.requestFocusInWindow();
                });
    }

    private void clearRegisterForm() {
        regName.setText("");
        regUsername.setText("");
        regPassword.setText("");
        regConfirm.setText("");
    }
}
