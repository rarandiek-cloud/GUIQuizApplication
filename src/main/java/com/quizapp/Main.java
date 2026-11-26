package com.quizapp;

import com.quizapp.gui.QuizAppFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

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
            setLookAndFeel();
            if (startupWarning != null) {
                JOptionPane.showMessageDialog(null, startupWarning, "Invalid arguments",
                        JOptionPane.WARNING_MESSAGE);
            }
            new QuizAppFrame(context).start();
        });
    }

    private static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException e) {
            System.err.println("Could not apply system look and feel: " + e.getMessage());
        }
    }
}
