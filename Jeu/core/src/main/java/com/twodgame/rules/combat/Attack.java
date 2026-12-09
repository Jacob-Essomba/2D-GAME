package com.twodgame.rules.combat;

import com.twodgame.rules.entities.Combatant;
import com.twodgame.rules.entities.Entity;

/**
 * Un coup : zone devant le héros + dégâts.
 * Vit peu longtemps : le monde l'applique aux cibles touchées.
 */
public class Attack {

    public static final float HITBOX_SIZE = 22f;
    public static final float ACTIVE_SECONDS = 0.12f;

    private final float x;
    private final float y;
    private final float width;
    private final float height;
    private final int damage;
    private float secondsRemaining;
    private boolean spent;

    public Attack(float x, float y, float width, float height, int damage, float activeSeconds) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.damage = damage;
        this.secondsRemaining = activeSeconds;
    }

    public void update(float deltaSeconds) {
        if (spent) {
            return;
        }
        secondsRemaining -= deltaSeconds;
        if (secondsRemaining <= 0f) {
            spent = true;
        }
    }

    public boolean isActive() {
        return !spent && secondsRemaining > 0f;
    }

    public boolean overlaps(Entity other) {
        if (other == null) {
            return false;
        }
        return x < other.getX() + other.getWidth()
                && x + width > other.getX()
                && y < other.getY() + other.getHeight()
                && y + height > other.getY();
    }

    public void applyTo(Combatant target) {
        if (!isActive() || target == null || target.isDead()) {
            return;
        }
        if (overlaps(target)) {
            target.takeDamage(damage);
        }
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public int getDamage() {
        return damage;
    }
}
