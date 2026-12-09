package com.twodgame.view.sprites;

/**
 * 8 directions d'un sheet idle (ordre export DA : S → SE → E → NE → N → NW → W → SW).
 */
public final class Direction8 {

    public static final int SOUTH = 0;
    public static final int COUNT = 8;

    private Direction8() {
    }

    /** Index de frame 0..7 depuis un vecteur (Y vers le haut). Défaut : sud. */
    public static int fromFacing(float facingX, float facingY) {
        if (facingX * facingX + facingY * facingY < 1e-6f) {
            return SOUTH;
        }
        double angle = Math.atan2(facingX, -facingY);
        if (angle < 0d) {
            angle += Math.PI * 2d;
        }
        return ((int) Math.floor((angle + Math.PI / 8d) / (Math.PI / 4d))) % COUNT;
    }
}
