package com.twodgame.rules.entities;

/**
 * Feu de camp de fin. Le soin est déclenché par la bergère (étape ReturnToHamlet).
 * Ici : présence dans le monde (et plus tard lumière).
 */
public class Campfire extends Entity {

    public Campfire(float x, float y) {
        super(x, y, 20f, 20f);
    }

    @Override
    public void update(float deltaSeconds) {
        // décor vivant plus tard (animation / halo)
    }
}
