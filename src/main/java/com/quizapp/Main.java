package com.quizapp;

import com.quizapp.gui.QuizAppFrame;
import com.quizapp.gui.theme.PurrimerTheme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Entry point of the Java Quiz Application.
 */
public class Main {

    public static void main(String[] args) {
        AppArguments arguments;
        String argumentError = null;

        try {
            arguments = AppArguments.parse(args);
        } catch (IllegalArgumentException e) {
            // Invalid arguments: tell the user and continue with the defaults
            argumentError = e.getMessage() + "\n" + AppArguments.USAGE + "\n\nStarting with default settings.";
            System.err.println(argumentError);
            arguments = AppArguments.defaults();
        }

        AppContext context = new AppContext(arguments);
        String startupWarning = argumentError;

        SwingUtilities.invokeLater(() -> {
            PurrimerTheme.install();
            if (startupWarning != null) {
                JOptionPane.showMessageDialog(null, startupWarning, "Invalid arguments",
                        JOptionPane.WARNING_MESSAGE);
            }
            new QuizAppFrame(context).start();
        });
    }
}
