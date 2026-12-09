package com.twodgame.rules.items;

import com.twodgame.rules.entities.Entity;
import com.twodgame.rules.entities.Player;

/**
 * Objet par terre : épée plantée, potion lâchée par une bête, etc.
 * Au contact, l'{@link Item} décide de l'effet.
 */
public class Pickup extends Entity {

    public static final float DEFAULT_SIZE = 12f;
    /** Durée de vie d'une potion au sol après la mort d'un ennemi. */
    public static final float POTION_LIFETIME_SECONDS = 10f;
    /** Délai court avant ramassage d'un butin lâché, pour qu'il reste visible au sol. */
    public static final float DROP_PICKUP_DELAY_SECONDS = 0.45f;

    private final Item item;
    private float secondsRemaining;
    private final boolean hasLifetime;
    private float spawnGraceSeconds;

    public Pickup(float x, float y, Item item, float lifetimeSeconds) {
        this(x, y, item, lifetimeSeconds, 0f);
    }

    public Pickup(float x, float y, Item item, float lifetimeSeconds, float spawnGraceSeconds) {
        super(x, y, DEFAULT_SIZE, DEFAULT_SIZE);
        this.item = item;
        this.hasLifetime = lifetimeSeconds >= 0f;
        this.secondsRemaining = lifetimeSeconds;
        this.spawnGraceSeconds = Math.max(0f, spawnGraceSeconds);
    }

    /** Épée dans la souche : pas de timer. */
    public static Pickup sword(float x, float y) {
        return new Pickup(x, y, new Sword(), -1f);
    }

    /** Potion posée sur la carte (point Tiled) : pas de timer. */
    public static Pickup potion(float x, float y) {
        return new Pickup(x, y, new BerryPotion(), -1f);
    }

    /**
     * Potion lâchée à la mort d'un ennemi (sauf le boss).
     * Disparaît après {@link #POTION_LIFETIME_SECONDS}.
     */
    public static Pickup potionDroppedByEnemy(float x, float y) {
        return new Pickup(x, y, new BerryPotion(), POTION_LIFETIME_SECONDS, DROP_PICKUP_DELAY_SECONDS);
    }

    @Override
    public void update(float deltaSeconds) {
        if (!active) {
            return;
        }
        if (spawnGraceSeconds > 0f) {
            spawnGraceSeconds = Math.max(0f, spawnGraceSeconds - deltaSeconds);
        }
        if (!hasLifetime) {
            return;
        }
        secondsRemaining -= deltaSeconds;
        if (secondsRemaining <= 0f) {
            active = false;
        }
    }

    /** Si le joueur touche l'objet, l'Item agit. */
    public void tryCollect(Player player) {
        if (!active || spawnGraceSeconds > 0f || player == null || player.isDead()) {
            return;
        }
        if (!overlaps(player)) {
            return;
        }
        if (item.tryGive(player)) {
            active = false;
        }
    }

    public Item getItem() {
        return item;
    }

    public boolean isSword() {
        return item instanceof Sword;
    }

    public boolean isPotion() {
        return item instanceof BerryPotion;
    }

    public boolean hasLifetime() {
        return hasLifetime;
    }

    public float getSecondsRemaining() {
        return secondsRemaining;
    }
}
