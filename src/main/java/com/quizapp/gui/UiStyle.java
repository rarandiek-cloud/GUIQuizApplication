package com.quizapp.gui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Shared colours, fonts and small component factories.
 */
final class UiStyle {

    static final Color HEADER_BG = new Color(0x1F, 0x4E, 0x79);
    static final Color HEADER_FG = Color.WHITE;
    static final Color HEADER_SUB_FG = new Color(0xD6, 0xE4, 0xF0);
    static final Color BACKGROUND = new Color(0xF4, 0xF6, 0xF9);

    static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    static final Font SUBTITLE_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    static final Font BODY_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    static final Font QUESTION_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 17);
    static final Font MONO_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 16);

    private UiStyle() {
    }

    /** A coloured banner with a title and an optional subtitle. */
    static JPanel header(JLabel title, JLabel subtitle) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(HEADER_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        title.setFont(TITLE_FONT);
        title.setForeground(HEADER_FG);
        panel.add(title);

        if (subtitle != null) {
            subtitle.setFont(SUBTITLE_FONT);
            subtitle.setForeground(HEADER_SUB_FG);
            panel.add(subtitle);
        }
        return panel;
    }

    static JButton button(String text) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(Math.max(120, button.getPreferredSize().width + 24), 36));
        return button;
    }

    static JButton topicButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(360, 48));
        return button;
    }
}
