package com.quizapp.gui;

import com.formdev.flatlaf.FlatClientProperties;
import com.quizapp.gui.theme.PurrimerFonts;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.LayoutManager;

/**
 * Small factories for the Purrimer building blocks shared by every screen.
 * Colours come from the theme (see {@code com.quizapp.gui.theme}); nothing here hard-codes one.
 */
final class UiStyle {

    /** Left and right page margin. */
    static final int GUTTER = 32;

    private UiStyle() {
    }

    /**
     * The page header: a Quicksand page title, an optional muted subtitle, and the theme switch.
     */
    static JPanel pageHeader(JLabel title, JLabel subtitle) {
        JPanel text = transparent(null);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        title.setFont(PurrimerFonts.titleLarge());
        text.add(title);
        if (subtitle != null) {
            text.add(label(subtitle, PurrimerFonts.bodyMedium(), "muted"));
        }

        JPanel toggle = transparent(new BorderLayout());
        toggle.add(new ThemeToggleButton(), BorderLayout.NORTH);

        JPanel header = transparent(new BorderLayout(16, 0));
        header.setBorder(BorderFactory.createEmptyBorder(32, GUTTER, 16, GUTTER));
        header.add(text, BorderLayout.CENTER);
        header.add(toggle, BorderLayout.EAST);
        return header;
    }

    /**
     * The row of buttons at the bottom of a page: {@code left} on the left, {@code right} on the right.
     * Put the page's accepting button last.
     */
    static JPanel footer(JComponent[] left, JComponent... right) {
        JPanel leftPanel = transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (JComponent c : left) {
            leftPanel.add(c);
        }
        JPanel rightPanel = transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        for (JComponent c : right) {
            rightPanel.add(c);
        }
        JPanel footer = transparent(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(16, GUTTER - 8, 24, GUTTER - 8));
        footer.add(leftPanel, BorderLayout.WEST);
        footer.add(rightPanel, BorderLayout.EAST);
        return footer;
    }

    /** A default (secondary) button. */
    static JButton button(String text) {
        return new JButton(text);
    }

    /** The primary button: at most one per view, for its most important action. */
    static JButton primaryButton(String text) {
        return styleClass(new JButton(text), "primary");
    }

    /** A button for a destructive action: red text, red fill on hover. */
    static JButton dangerButton(String text) {
        return styleClass(new JButton(text), "danger");
    }

    /** A button without a border, for quiet inline actions. */
    static JButton invisibleButton(String text) {
        JButton button = new JButton(text);
        button.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        return button;
    }

    /**
     * Sets a label's font and colour role.
     *
     * @param role a text role from the theme ("muted", "success", "danger"), or null for default text
     */
    static JLabel label(JLabel label, Font font, String role) {
        label.setFont(font);
        if (role != null) {
            styleClass(label, role);
        }
        return label;
    }

    static JLabel label(String text, Font font, String role) {
        return label(new JLabel(text), font, role);
    }

    /** Applies a style class defined in the theme (for example {@code [style]Button.primary}). */
    static <T extends JComponent> T styleClass(T component, String styleClass) {
        component.putClientProperty(FlatClientProperties.STYLE_CLASS, styleClass);
        return component;
    }

    /**
     * Wraps page content so it scrolls on a short window instead of being squeezed or cut off.
     * The scroll bar only appears when it is needed.
     */
    static JScrollPane scrollable(JComponent content) {
        JScrollPane scroller = new JScrollPane(content);
        scroller.setBorder(BorderFactory.createEmptyBorder());
        scroller.setOpaque(false);
        scroller.getViewport().setOpaque(false);
        scroller.getVerticalScrollBar().setUnitIncrement(16);
        return scroller;
    }

    /** A panel that lets its parent's background show through. */
    static JPanel transparent(LayoutManager layout) {
        JPanel panel = layout != null ? new JPanel(layout) : new JPanel();
        panel.setOpaque(false);
        return panel;
    }
}
