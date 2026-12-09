package com.twodgame.view.lighting;

/**
 * Ambiance visuelle d'une zone (teinte + densité du voile).
 */
public enum AtmosphereMood {
    /** Hameau de jour : presque pas de voile. */
    DAY(0.05f, 0.06f, 0.10f, 0.08f),
    /** Orée, fin d'après-midi. */
    AFTERNOON(0.35f, 0.18f, 0.08f, 0.28f),
    /** Forêt, crépuscule. */
    DUSK(0.12f, 0.08f, 0.22f, 0.45f),
    /** Retour / nuit. */
    NIGHT(0.02f, 0.04f, 0.12f, 0.62f);

    public final float veilR;
    public final float veilG;
    public final float veilB;
    public final float veilAlpha;

    AtmosphereMood(float veilR, float veilG, float veilB, float veilAlpha) {
        this.veilR = veilR;
        this.veilG = veilG;
        this.veilB = veilB;
        this.veilAlpha = veilAlpha;
    }
}
