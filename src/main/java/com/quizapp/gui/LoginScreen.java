package com.quizapp.gui;

import com.quizapp.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.Optional;

/**
 * Login and user registration screen.
 */
public class LoginScreen extends BaseScreen {

    private final JTabbedPane tabs = new JTabbedPane();

    private final JTextField loginUsername = new JTextField(20);
    private final JPasswordField loginPassword = new JPasswordField(20);

    private final JTextField regName = new JTextField(20);
    private final JTextField regUsername = new JTextField(20);
    private final JPasswordField regPassword = new JPasswordField(20);
    private final JPasswordField regConfirm = new JPasswordField(20);

    public LoginScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.header(new JLabel("Java Quiz Application"),
                new JLabel("Log in or create an account to start a quiz")), java.awt.BorderLayout.NORTH);

        tabs.setFont(UiStyle.BODY_FONT);
        tabs.addTab("Login", buildLoginForm());
        tabs.addTab("Register", buildRegisterForm());

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(tabs);
        add(center, java.awt.BorderLayout.CENTER);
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
        JButton loginButton = UiStyle.button("Login");
        loginButton.addActionListener(e -> login());
        loginPassword.addActionListener(e -> login());   // Enter key
        loginUsername.addActionListener(e -> loginPassword.requestFocusInWindow());

        return form(
                new String[]{"Username", "Password"},
                new JComponent[]{loginUsername, loginPassword},
                loginButton);
    }

    private JPanel buildRegisterForm() {
        JButton registerButton = UiStyle.button("Create account");
        registerButton.addActionListener(e -> register());
        regConfirm.addActionListener(e -> register());

        return form(
                new String[]{"Full name", "Username", "Password", "Confirm password"},
                new JComponent[]{regName, regUsername, regPassword, regConfirm},
                registerButton);
    }

    private static JPanel form(String[] labels, JComponent[] fields, JButton submit) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i] + ":");
            label.setFont(UiStyle.BODY_FONT);
            fields[i].setFont(UiStyle.BODY_FONT);

            c.gridx = 0;
            c.gridy = i;
            c.fill = GridBagConstraints.NONE;
            panel.add(label, c);

            c.gridx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            panel.add(fields[i], c);
        }

        c.gridx = 1;
        c.gridy = labels.length;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.EAST;
        c.insets = new Insets(16, 6, 6, 6);
        panel.add(submit, c);
        return panel;
    }

    private void login() {
        String username = loginUsername.getText();
        char[] passwordChars = loginPassword.getPassword();
        String password = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        Optional<Optional<User>> outcome = callSafely("Login",
                () -> context().getAuthService().login(username, password));

        outcome.ifPresent(user -> {
            if (user.isPresent()) {
                context().setCurrentUser(user.get());
                app.showMainMenu();
            } else {
                showError("Login failed", "Invalid username or password.");
                loginPassword.setText("");
                loginPassword.requestFocusInWindow();
            }
        });
    }

    private void register() {
        String password = new String(regPassword.getPassword());
        String confirm = new String(regConfirm.getPassword());

        if (!password.equals(confirm)) {
            showError("Registration failed", "The two passwords do not match.");
            return;
        }

        callSafely("Registration",
                () -> context().getAuthService().register(regName.getText(), regUsername.getText(), password))
                .ifPresent(user -> {
                    showInfo("Registration successful",
                            "Account created for " + user.getName() + ".\nYou can now log in.");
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
