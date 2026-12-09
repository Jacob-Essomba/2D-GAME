package com.twodgame.rules.input;

/**
 * Préréglages de déplacement. Attaque / interagir / pause restent communs.
 * Les flèches restent toujours actives en plus (voir LibGdxInput).
 */
public enum ControlPreset {
    ARROWS("Flèches"),
    /** AZERTY projet : Z haut, W bas, Q gauche, S droite. */
    ZQSD("Z W Q S");

    private final String label;

    ControlPreset(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
