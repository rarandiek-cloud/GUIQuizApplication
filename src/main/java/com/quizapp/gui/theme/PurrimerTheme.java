package com.quizapp.gui.theme;

import com.formdev.flatlaf.FlatLaf;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * Installs the Purrimer design system as the Swing look and feel and switches between its
 * light (Blanc) and dark (Noir) themes. The chosen theme is remembered between runs.
 */
public final class PurrimerTheme {

    private static final String PREFS_NODE = "com/quizapp";
    private static final String PREFS_KEY = "theme";
    private static final String BLANC = "blanc";
    private static final String NOIR = "noir";

    private PurrimerTheme() {
    }

    /** Sets up the saved theme (Blanc the first time). Call once, on the event dispatch thread. */
    public static void install() {
        // Adds this package's FlatLaf.properties: the mapping of Purrimer tokens onto components
        FlatLaf.registerCustomDefaultsSource("com.quizapp.gui.theme");
        setUp(NOIR.equals(loadChoice()));
    }

    /** Switches between Blanc and Noir in every open window and remembers the choice. */
    public static void toggle() {
        boolean dark = !isDark();
        setUp(dark);
        FlatLaf.updateUI();
        saveChoice(dark ? NOIR : BLANC);
    }

    public static boolean isDark() {
        return UIManager.getLookAndFeel() instanceof PurrimerNoirLaf;
    }

    /**
     * Looks up a Purrimer colour token in the current theme, e.g. {@code color("borderColor-default")}.
     * Custom-painted components call this while painting, so they follow a theme switch.
     */
    public static Color color(String token) {
        Color color = UIManager.getColor("Purrimer." + token);
        if (color == null) {
            System.err.println("[Theme] Unknown colour token: " + token);
            return UIManager.getColor("Label.foreground");
        }
        return color;
    }

    private static void setUp(boolean dark) {
        if (!FlatLaf.setup(dark ? new PurrimerNoirLaf() : new PurrimerBlancLaf())) {
            System.err.println("[Theme] Could not set up the Purrimer look and feel.");
        }
        applyFonts();
    }

    /** Mona Sans 14 for all text; buttons, tabs and table headers at weight 600. */
    private static void applyFonts() {
        UIManager.put("defaultFont", new FontUIResource(PurrimerFonts.bodyMedium()));
        FontUIResource strong = new FontUIResource(PurrimerFonts.bodyMediumStrong());
        UIManager.put("Button.font", strong);
        UIManager.put("ToggleButton.font", strong);
        UIManager.put("TabbedPane.font", strong);
        UIManager.put("TableHeader.font", strong);
    }

    private static String loadChoice() {
        try {
            return Preferences.userRoot().node(PREFS_NODE).get(PREFS_KEY, BLANC);
        } catch (SecurityException | IllegalStateException e) {
            return BLANC;
        }
    }

    private static void saveChoice(String theme) {
        try {
            Preferences prefs = Preferences.userRoot().node(PREFS_NODE);
            prefs.put(PREFS_KEY, theme);
            prefs.flush();
        } catch (BackingStoreException | SecurityException | IllegalStateException e) {
            System.err.println("[Theme] Could not remember the theme: " + e.getMessage());
        }
    }
}
