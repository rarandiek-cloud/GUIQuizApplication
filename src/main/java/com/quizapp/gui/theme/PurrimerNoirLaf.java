package com.quizapp.gui.theme;

import com.formdev.flatlaf.FlatDarkLaf;

/**
 * Purrimer's dark theme, Noir: chalk on near-black.
 * Its token values are in {@code PurrimerNoirLaf.properties}, which FlatLaf loads by class name.
 */
public class PurrimerNoirLaf extends FlatDarkLaf {

    public static final String NAME = "Purrimer Noir";

    @Override
    public String getName() {
        return NAME;
    }
}
