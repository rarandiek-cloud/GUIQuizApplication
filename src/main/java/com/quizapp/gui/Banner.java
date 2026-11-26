package com.quizapp.gui;

import com.quizapp.gui.theme.PurrimerFonts;
import com.quizapp.gui.theme.PurrimerTheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Purrimer's Banner: a short message about a section, on its role's muted fill with a faint
 * hairline in the role colour. The title says the outcome in a word or two, so the colour
 * never carries the meaning on its own. Hidden until {@link #show} is called.
 */
final class Banner extends JPanel {

    enum Kind {
        INFO("info"), SUCCESS("success"), CRITICAL("danger");

        private final String role;

        Kind(String role) {
            this.role = role;
        }
    }

    private static final int RADIUS = 16;

    private final JLabel title = UiStyle.label("", PurrimerFonts.bodyMediumStrong(), null);
    private final JTextArea body = UiStyle.wrappingText("", PurrimerFonts.bodyMedium());
    private Kind kind = Kind.INFO;

    Banner() {
        super(new BorderLayout(0, 2));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        add(title, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        setVisible(false);
    }

    void show(Kind kind, String titleText, String message) {
        this.kind = kind;
        title.setText(titleText);
        body.setText(message);
        getAccessibleContext().setAccessibleName(titleText + ". " + message);
        setVisible(true);
        revalidate();
        repaint();
    }

    void clear() {
        setVisible(false);
        revalidate();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(PurrimerTheme.color("bgColor-" + kind.role + "-muted"));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 2 * RADIUS, 2 * RADIUS));
            Color line = PurrimerTheme.color("fgColor-" + kind.role);
            g2.setColor(new Color(line.getRed(), line.getGreen(), line.getBlue(), 89)); // 35%
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1,
                    2 * RADIUS - 1, 2 * RADIUS - 1));
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
