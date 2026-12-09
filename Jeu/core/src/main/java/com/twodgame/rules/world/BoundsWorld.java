package com.twodgame.rules.world;

import com.twodgame.rules.entities.Player;

/**
 * Monde simple : bords de la fenêtre = murs (pour étourdir le sanglier).
 * Remplacé plus tard par la collision Tiled.
 */
public class BoundsWorld implements WorldQuery {

    private final float width;
    private final float height;
    private Player player;

    public BoundsWorld(float width, float height) {
        this.width = width;
        this.height = height;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    @Override
    public Player player() {
        return player;
    }

    @Override
    public boolean blocked(float x, float y, float w, float h) {
        return x < 0f || y < 0f || x + w > width || y + h > height;
    }
}
