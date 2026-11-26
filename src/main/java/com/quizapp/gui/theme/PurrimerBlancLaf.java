package com.quizapp.gui.theme;

import com.formdev.flatlaf.FlatLightLaf;

/**
 * Purrimer's light theme, Blanc: ink on near-white paper.
 * Its token values are in {@code PurrimerBlancLaf.properties}, which FlatLaf loads by class name.
 */
public class PurrimerBlancLaf extends FlatLightLaf {

    public static final String NAME = "Purrimer Blanc";

    @Override
    public String getName() {
        return NAME;
    }
}
