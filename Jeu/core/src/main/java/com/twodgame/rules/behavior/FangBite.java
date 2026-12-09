package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.WorldQuery;

/** Morsure à courte portée, avec temps d'attente entre deux coups. */
public class FangBite implements AttackPattern {

    private final int damage;
    private final float range;
    private final float cooldownSeconds;
    private float cooldownRemaining;

    public FangBite(int damage, float range, float cooldownSeconds) {
        this.damage = damage;
        this.range = range;
        this.cooldownSeconds = cooldownSeconds;
    }

    @Override
    public void update(Enemy enemy, WorldQuery world, float deltaSeconds) {
        if (cooldownRemaining > 0f) {
            cooldownRemaining -= deltaSeconds;
        }

        Player player = world.player();
        if (player == null || player.isDead()) {
            return;
        }

        float dx = Chase.centerX(player) - Chase.centerX(enemy);
        float dy = Chase.centerY(player) - Chase.centerY(enemy);
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        if (distance > range || cooldownRemaining > 0f) {
            return;
        }

        player.takeDamage(damage);
        cooldownRemaining = cooldownSeconds;
    }
}
