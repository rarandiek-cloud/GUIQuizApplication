package com.quizapp.gui;

import com.formdev.flatlaf.FlatClientProperties;
import com.quizapp.gui.theme.PurrimerTheme;

import javax.swing.JButton;

/**
 * Switches the whole application between the Blanc (light) and Noir (dark) themes.
 * Every page header carries one; its label always names the theme it switches to.
 */
final class ThemeToggleButton extends JButton {

    ThemeToggleButton() {
        putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        addActionListener(e -> PurrimerTheme.toggle());
        refreshText();
    }

    /** Called for every button when the theme changes, so the label stays correct everywhere. */
    @Override
    public void updateUI() {
        super.updateUI();
        refreshText();
    }

    private void refreshText() {
        setText(PurrimerTheme.isDark() ? "Use light theme" : "Use dark theme");
    }
}
