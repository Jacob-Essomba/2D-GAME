package com.twodgame.rules.entities;

import com.twodgame.rules.behavior.AttackPattern;
import com.twodgame.rules.behavior.MovementStrategy;
import com.twodgame.rules.world.WorldQuery;

/**
 * Une bête. Une seule classe : le comportement vient des stratégies branchées.
 */
public class Enemy extends Combatant {

    private final EnemyType type;
    private final MovementStrategy movement;
    private final AttackPattern attack;
    private final boolean dropsPotion;
    private WorldQuery world;
    private boolean charging;

    public Enemy(
            float x,
            float y,
            float width,
            float height,
            int maxHp,
            EnemyType type,
            MovementStrategy movement,
            AttackPattern attack,
            boolean dropsPotion
    ) {
        super(x, y, width, height, maxHp);
        this.type = type;
        this.movement = movement;
        this.attack = attack;
        this.dropsPotion = dropsPotion;
    }

    public void setWorld(WorldQuery world) {
        this.world = world;
    }

    public EnemyType getType() {
        return type;
    }

    public boolean dropsPotion() {
        return dropsPotion;
    }

    public void setCharging(boolean charging) {
        this.charging = charging;
    }

    public boolean isCharging() {
        return charging;
    }

    /** Niveau affiché au-dessus de la tête de l'ennemi. */
    public int getLevel() {
        return switch (type) {
            case WISP, WOLF -> 1;
            case BOAR -> 2;
            case MONSTER -> 3;
            case BEAR -> 2;
        };
    }

    @Override
    protected float invincibilityDuration() {
        // Juste le temps d'un coup d'épée (0.12s) pour que chaque frappe du joueur touche.
        return 0.16f;
    }

    @Override
    public void update(float deltaSeconds) {
        tickInvincibility(deltaSeconds);
        if (isDead() || world == null) {
            return;
        }
        movement.update(this, world, deltaSeconds);
        attack.update(this, world, deltaSeconds);
    }
}
