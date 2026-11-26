package com.quizapp.gui;

import com.quizapp.gui.theme.PurrimerFonts;
import com.quizapp.gui.theme.PurrimerTheme;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;

/**
 * Purrimer's Card: a bordered, lifted box with an optional header and divided rows.
 * <p>
 * It paints a {@code bgColor-default} fill with a 16px radius, a {@code borderColor-default}
 * hairline and a soft {@code shadow-resting-small} lift. The header sits on {@code bgColor-muted}
 * with a hairline beneath it. Colours are looked up while painting, so the card follows a theme switch.
 */
class CardPanel extends JPanel {

    private static final int RADIUS = 16;
    /** Room around the box for the shadow: it spreads 3px and drops 1px. */
    private static final Insets SHADOW = new Insets(2, 3, 4, 3);

    private final JPanel header;
    private final JPanel body = new JPanel();

    /** A card without a header. */
    CardPanel() {
        this(null);
    }

    /** @param title the header title, or null for a card without a header */
    CardPanel(String title) {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(SHADOW));

        if (title != null) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(PurrimerFonts.titleSmall());
            header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            header.add(titleLabel, BorderLayout.WEST);
            add(header, BorderLayout.NORTH);
        } else {
            header = null;
        }

        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        add(body, BorderLayout.CENTER);
    }

    /**
     * Adds a row to the card's body. Rows after the first get a {@code borderColor-muted} rule above.
     */
    <T extends JComponent> T addRow(T row) {
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (body.getComponentCount() > 0) {
            row.setBorder(BorderFactory.createCompoundBorder(new DividerBorder(), row.getBorder()));
        }
        body.add(row);
        return row;
    }

    /** Removes every row. */
    void clearRows() {
        body.removeAll();
    }

    /** Replaces the body with one component, padded by {@code padding} pixels on every side. */
    void setContent(JComponent content, int padding) {
        body.removeAll();
        body.setLayout(new BorderLayout());
        body.setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
        body.add(content, BorderLayout.CENTER);
    }

    private RoundRectangle2D.Float box() {
        Insets in = getInsets();
        return new RoundRectangle2D.Float(in.left, in.top,
                getWidth() - in.left - in.right, getHeight() - in.top - in.bottom,
                2 * RADIUS, 2 * RADIUS);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D.Float box = box();

            // shadow-resting-small: a 3px blur dropped 1px, built from three spreading layers
            Color blur = PurrimerTheme.color("shadow-resting-small-blur");
            g2.setColor(new Color(blur.getRed(), blur.getGreen(), blur.getBlue(), blur.getAlpha() / 3));
            for (int spread = 3; spread >= 1; spread--) {
                g2.fill(new RoundRectangle2D.Float(box.x - spread, box.y + 1 - spread,
                        box.width + 2 * spread, box.height + 2 * spread,
                        2 * (RADIUS + spread), 2 * (RADIUS + spread)));
            }
            // ...and the crisp 1px edge under the box
            g2.setColor(PurrimerTheme.color("shadow-resting-small-edge"));
            g2.fill(new RoundRectangle2D.Float(box.x, box.y + 1, box.width, box.height, 2 * RADIUS, 2 * RADIUS));

            g2.setColor(PurrimerTheme.color("bgColor-default"));
            g2.fill(box);

            if (header != null) {
                g2.clip(box);
                g2.setColor(PurrimerTheme.color("bgColor-muted"));
                g2.fillRect(header.getX(), header.getY(), header.getWidth(), header.getHeight());
            }
        } finally {
            g2.dispose();
        }
    }

    @Override
    protected void paintChildren(Graphics g) {
        Shape box = box();
        Graphics2D clipped = (Graphics2D) g.create();
        try {
            // Keep opaque children (tables, headers) inside the rounded corners
            clipped.clip(box);
            super.paintChildren(clipped);
            if (header != null) {
                clipped.setColor(PurrimerTheme.color("borderColor-default"));
                clipped.fillRect(header.getX(), header.getY() + header.getHeight() - 1, header.getWidth(), 1);
            }
        } finally {
            clipped.dispose();
        }

        // The hairline goes on top, so it also smooths the clipped corners
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D.Float b = box();
            g2.setColor(PurrimerTheme.color("borderColor-default"));
            g2.draw(new RoundRectangle2D.Float(b.x + 0.5f, b.y + 0.5f, b.width - 1, b.height - 1,
                    2 * RADIUS - 1, 2 * RADIUS - 1));
        } finally {
            g2.dispose();
        }
    }

    /** Repaints of the card's children start here, so they are always clipped to the rounded box. */
    @Override
    protected boolean isPaintingOrigin() {
        return true;
    }

    /** The 1px {@code borderColor-muted} rule between rows. */
    static final class DividerBorder extends AbstractBorder {
        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(1, 0, 0, 0);
            return insets;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            g.setColor(PurrimerTheme.color("borderColor-muted"));
            g.fillRect(x, y, width, 1);
        }
    }
}
