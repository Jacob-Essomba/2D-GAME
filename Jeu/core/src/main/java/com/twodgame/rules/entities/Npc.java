package com.twodgame.rules.entities;

/**
 * PNJ : on lui parle, on ne le blesse pas.
 * N'étend pas Combatant.
 */
public abstract class Npc extends Entity implements Interactable {

    protected Npc(float x, float y, float width, float height) {
        super(x, y, width, height);
    }

    public boolean isNear(Player player, float range) {
        if (player == null) {
            return false;
        }
        float dx = (x + width * 0.5f) - (player.getX() + player.getWidth() * 0.5f);
        float dy = (y + height * 0.5f) - (player.getY() + player.getHeight() * 0.5f);
        return dx * dx + dy * dy <= range * range;
    }
}
