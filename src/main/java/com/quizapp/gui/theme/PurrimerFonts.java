package com.quizapp.gui.theme;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;

/**
 * The Purrimer type styles, loaded from the font files bundled under {@code /fonts}.
 * <p>
 * Each weight is its own static font file, so weights come from {@code deriveFont} on the
 * right face and never from {@code Font.BOLD}, which would synthesize a heavier weight.
 * If a file cannot be loaded, the matching logical font is used instead.
 */
public final class PurrimerFonts {

    /** Mona Sans 400: the interface text. */
    private static final Font SANS = load("/fonts/mona-sans/MonaSans-Regular.ttf", Font.SANS_SERIF, Font.PLAIN);
    /** Mona Sans 600: buttons, labels, emphasis. */
    private static final Font SANS_SEMIBOLD = load("/fonts/mona-sans/MonaSans-SemiBold.ttf", Font.SANS_SERIF, Font.BOLD);
    /** Mona Sans Mono 400: code blocks. */
    private static final Font MONO = load("/fonts/mona-sans/MonaSansMono-Regular.ttf", Font.MONOSPACED, Font.PLAIN);
    /**
     * Quicksand for titles. The design system asks for weight 600, but Quicksand's authors publish
     * no 600 static file and Java cannot select a weight from the variable font, so titles use the
     * official 500 file: the closest weight that stays within the "never above 600" rule.
     */
    private static final Font HEADING = load("/fonts/quicksand/Quicksand-Medium.ttf", Font.SANS_SERIF, Font.BOLD);
    /** JetBrains Mono 500: figures that are the point of a block. */
    private static final Font NUMERIC = load("/fonts/jetbrains-mono/JetBrainsMono-Medium.ttf", Font.MONOSPACED, Font.PLAIN);

    private PurrimerFonts() {
    }

    /** text-title-large: the one page title. */
    public static Font titleLarge() {
        return HEADING.deriveFont(32f);
    }

    /** text-title-medium: sections, dialog titles, the quiz question. */
    public static Font titleMedium() {
        return HEADING.deriveFont(20f);
    }

    /** text-title-small: card headers. */
    public static Font titleSmall() {
        return HEADING.deriveFont(16f);
    }

    /** text-body-large: lead text and answer options. */
    public static Font bodyLarge() {
        return SANS.deriveFont(16f);
    }

    /** text-body-medium: the default UI text. */
    public static Font bodyMedium() {
        return SANS.deriveFont(14f);
    }

    /** text-body-medium at weight 600: buttons, field labels, row titles. */
    public static Font bodyMediumStrong() {
        return SANS_SEMIBOLD.deriveFont(14f);
    }

    /** text-body-small: metadata and stat labels. */
    public static Font bodySmall() {
        return SANS.deriveFont(12f);
    }

    /** text-code-block. */
    public static Font codeBlock() {
        return MONO.deriveFont(13f);
    }

    /** text-stat: stat tiles. */
    public static Font stat() {
        return NUMERIC.deriveFont(32f);
    }

    private static Font load(String resource, String fallbackFamily, int fallbackStyle) {
        try (InputStream in = PurrimerFonts.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("the file is missing");
            }
            Font font = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (IOException | FontFormatException e) {
            System.err.println("[Fonts] Could not load " + resource + " (" + e.getMessage()
                    + "). Using " + fallbackFamily + " instead.");
            return new Font(fallbackFamily, fallbackStyle, 14);
        }
    }
}
