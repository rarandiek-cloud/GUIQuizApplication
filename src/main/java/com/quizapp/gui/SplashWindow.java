package com.quizapp.gui;

import com.quizapp.gui.theme.PurrimerFonts;
import com.quizapp.gui.theme.PurrimerTheme;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Purrimer's SplashScreen: the card shown while the app connects to the database, so starting
 * the app (for example by double-clicking it) gives feedback straight away. A rounded card at
 * {@code borderRadius-xlarge} with {@code shadow-floating-large}, the title in
 * {@code text-title-large}, an indeterminate progress bar and a short message ending in "…".
 */
final class SplashWindow extends JWindow {

    private static final int RADIUS = 24;
    /** Room around the card for its shadow, when the window can be see-through. */
    private static final Insets SHADOW = new Insets(24, 40, 56, 40);

    private final JLabel message = UiStyle.label(" ", PurrimerFonts.bodyMedium(), "muted");
    private final boolean translucent;

    SplashWindow() {
        GraphicsDevice screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        translucent = screen.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
        Insets margin = translucent ? SHADOW : new Insets(0, 0, 0, 0);
        if (translucent) {
            setBackground(new Color(0, 0, 0, 0));
        }

        JLabel title = UiStyle.label("Java quiz application", PurrimerFonts.titleLarge(), null);
        JLabel subtitle = UiStyle.label("Multiple-choice quizzes on Java basics", PurrimerFonts.bodyMedium(), "muted");

        JProgressBar progress = new JProgressBar();
        progress.setIndeterminate(true);
        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        progress.getAccessibleContext().setAccessibleName("Starting");

        JPanel text = UiStyle.transparent(null);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        for (JComponent component : new JComponent[]{title, subtitle, spacer(32), progress, spacer(10), message}) {
            component.setAlignmentX(Component.LEFT_ALIGNMENT);
            text.add(component);
        }

        JPanel card = new Card(margin);
        card.setBorder(BorderFactory.createEmptyBorder(
                margin.top + 32, margin.left + 32, margin.bottom + 28, margin.right + 32));
        card.add(text, BorderLayout.CENTER);
        setContentPane(card);

        setSize(margin.left + margin.right + 440, margin.top + margin.bottom + 220);
        setLocationRelativeTo(null);
    }

    /** Shows what the app is doing, e.g. "Connecting to MySQL at localhost:3306…". */
    void setMessage(String text) {
        message.setText(text);
        getAccessibleContext().setAccessibleDescription(text);
    }

    private static JComponent spacer(int height) {
        JPanel spacer = UiStyle.transparent(null);
        spacer.setPreferredSize(new Dimension(0, height));
        spacer.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return spacer;
    }

    /** Paints the shadow and the card; colours are looked up while painting. */
    private final class Card extends JPanel {

        private final Insets margin;

        Card(Insets margin) {
            super(new BorderLayout());
            this.margin = margin;
            setOpaque(!translucent);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                float x = margin.left;
                float y = margin.top;
                float w = getWidth() - margin.left - margin.right;
                float h = getHeight() - margin.top - margin.bottom;

                if (translucent) {
                    // shadow-floating-large: a wide soft blur dropped well below, and a tighter edge
                    shadow(g2, PurrimerTheme.color("shadow-floating-large-blur"), x, y, w, h, 12, 24);
                    shadow(g2, PurrimerTheme.color("shadow-floating-large-edge"), x, y, w, h, 4, 6);
                } else {
                    g2.setColor(PurrimerTheme.color("bgColor-inset"));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }

                g2.setColor(PurrimerTheme.color("bgColor-default"));
                g2.fill(new RoundRectangle2D.Float(x, y, w, h, 2 * RADIUS, 2 * RADIUS));
                g2.setColor(PurrimerTheme.color("borderColor-default"));
                g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, 2 * RADIUS - 1, 2 * RADIUS - 1));
            } finally {
                g2.dispose();
            }
        }

        /** A blurred shadow built from stacked, spreading layers that together reach the token's alpha. */
        private void shadow(Graphics2D g2, Color color, float x, float y, float w, float h, int dropY, int blur) {
            int layers = Math.max(1, blur);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(),
                    Math.max(1, color.getAlpha() / layers)));
            for (int i = layers; i >= 1; i--) {
                float spread = i * (float) blur / layers;
                g2.fill(new RoundRectangle2D.Float(x - spread, y + dropY - spread, w + 2 * spread, h + 2 * spread,
                        2 * (RADIUS + spread), 2 * (RADIUS + spread)));
            }
        }
    }
}
