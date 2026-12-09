package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.WorldQuery;

/**
 * Blessure au contact des corps.
 * Option : seulement pendant une charge (sanglier).
 */
public class BodyContact implements AttackPattern {

    private final int damage;
    private final boolean onlyWhileCharging;

    public BodyContact(int damage, boolean onlyWhileCharging) {
        this.damage = damage;
        this.onlyWhileCharging = onlyWhileCharging;
    }

    @Override
    public void update(Enemy enemy, WorldQuery world, float deltaSeconds) {
        if (onlyWhileCharging && !enemy.isCharging()) {
            return;
        }

        Player player = world.player();
        if (player == null || player.isDead()) {
            return;
        }
        if (enemy.overlaps(player)) {
            player.takeDamage(damage);
        }
    }
}
