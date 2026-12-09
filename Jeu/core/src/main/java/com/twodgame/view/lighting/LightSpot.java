package com.twodgame.view.lighting;

/**
 * Une source de lumière à l'écran (halo).
 */
public final class LightSpot {

    public final float x;
    public final float y;
    public final float radius;
    public final float r;
    public final float g;
    public final float b;
    public final float strength;

    public LightSpot(float x, float y, float radius, float r, float g, float b, float strength) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.r = r;
        this.g = g;
        this.b = b;
        this.strength = strength;
    }

    public static LightSpot warm(float x, float y, float radius, float strength) {
        return new LightSpot(x, y, radius, 1f, 0.82f, 0.45f, strength);
    }

    public static LightSpot cyan(float x, float y, float radius, float strength) {
        return new LightSpot(x, y, radius, 0.45f, 0.90f, 1f, strength);
    }

    public static LightSpot violet(float x, float y, float radius, float strength) {
        return new LightSpot(x, y, radius, 0.70f, 0.35f, 0.95f, strength);
    }

    public static LightSpot softWhite(float x, float y, float radius, float strength) {
        return new LightSpot(x, y, radius, 0.95f, 0.95f, 0.90f, strength);
    }
}
