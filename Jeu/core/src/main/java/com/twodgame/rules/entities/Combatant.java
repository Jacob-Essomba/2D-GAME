package com.twodgame.rules.entities;

/**
 * Fille d'Entity : un être qui a des points de vie.
 * Le voyageur et les bêtes en héritent. La bergère et la petite fille, non.
 */
public abstract class Combatant extends Entity {

    protected int hp;
    protected int maxHp;
    protected float invincibleSecondsRemaining;

    protected Combatant(float x, float y, float width, float height, int maxHp) {
        super(x, y, width, height);
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    public void takeDamage(int amount) {
        if (amount <= 0 || isInvincible() || isDead()) {
            return;
        }
        hp = Math.max(0, hp - amount);
        invincibleSecondsRemaining = invincibilityDuration();
        if (hp == 0) {
            active = false;
        }
    }

    /** Durée d'invincibilité après un coup reçu (1 s par défaut pour le joueur). */
    protected float invincibilityDuration() {
        return 1f;
    }

    public void heal(int amount) {
        if (amount <= 0 || isDead()) {
            return;
        }
        hp = Math.min(maxHp, hp + amount);
    }

    /** Remet PV au max (reprise après mort). */
    public void reviveFull() {
        hp = maxHp;
        active = true;
        invincibleSecondsRemaining = 0f;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public boolean isInvincible() {
        return invincibleSecondsRemaining > 0f;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    /** Fait baisser le timer d'invincibilité. À appeler dans update. */
    protected void tickInvincibility(float deltaSeconds) {
        if (invincibleSecondsRemaining > 0f) {
            invincibleSecondsRemaining = Math.max(0f, invincibleSecondsRemaining - deltaSeconds);
        }
    }
}
