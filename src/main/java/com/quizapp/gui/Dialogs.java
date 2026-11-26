package com.quizapp.gui;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Message boxes whose buttons name their outcome ("Submit anyway", "Keep answering") instead of
 * Yes and No. The accepting button is always last, on the right.
 */
final class Dialogs {

    private Dialogs() {
    }

    /**
     * Asks a question with a cancel button and an accepting button.
     * For a destructive action the accepting button gets the danger style and focus starts on
     * cancel, so pressing Enter never does the riskier thing by accident. Otherwise the accepting
     * button is primary and has focus.
     *
     * @return true if the accepting button was pressed
     */
    static boolean confirm(Component parent, String title, String message,
                           String cancelLabel, String acceptLabel, boolean destructive) {
        JButton cancel = UiStyle.button(cancelLabel);
        JButton accept = destructive ? UiStyle.dangerButton(acceptLabel) : UiStyle.primaryButton(acceptLabel);
        return choose(parent, title, message, JOptionPane.QUESTION_MESSAGE, destructive ? 0 : 1,
                cancel, accept) == 1;
    }

    /**
     * Shows a message box with the given buttons, from left to right.
     *
     * @param focusIndex the button that has focus when the box opens
     * @return the index of the pressed button, or -1 if the box was closed
     */
    static int choose(Component parent, String title, String message, int messageType,
                      int focusIndex, JButton... buttons) {
        JOptionPane pane = new JOptionPane(message, messageType, JOptionPane.DEFAULT_OPTION,
                null, buttons, buttons[focusIndex]);
        for (JButton button : buttons) {
            button.addActionListener(e -> pane.setValue(button));
            // Enter presses the focused button, like Space
            InputMap keys = button.getInputMap(JComponent.WHEN_FOCUSED);
            keys.put(KeyStroke.getKeyStroke("ENTER"), "pressed");
            keys.put(KeyStroke.getKeyStroke("released ENTER"), "released");
        }

        JDialog dialog = pane.createDialog(parent, title);
        // JOptionPane makes the initially focused button the default button when the box opens,
        // which draws it as primary. Only a button that is primary already may keep that role.
        JButton focused = buttons[focusIndex];
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                SwingUtilities.invokeLater(() -> dialog.getRootPane().setDefaultButton(
                        "primary".equals(focused.getClientProperty(FlatClientProperties.STYLE_CLASS))
                                ? focused : null));
            }
        });
        dialog.setVisible(true);
        dialog.dispose();

        Object chosen = pane.getValue();
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i] == chosen) {
                return i;
            }
        }
        return -1;
    }
}
