package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.WorldQuery;

/**
 * Coup du monstre : crocs, puis griffes.
 * À 5 PV ou moins, l'attente entre deux coups baisse (phase enragée).
 */
public class AlternatingStrike implements AttackPattern {

    public static final int ENRAGE_HP = 5;

    private final int fangDamage;
    private final int clawDamage;
    private final float range;
    private final float calmCooldown;
    private final float enragedCooldown;

    private boolean nextIsFang = true;
    private float cooldownRemaining;

    public AlternatingStrike(int fangDamage, int clawDamage, float range, float calmCooldown, float enragedCooldown) {
        this.fangDamage = fangDamage;
        this.clawDamage = clawDamage;
        this.range = range;
        this.calmCooldown = calmCooldown;
        this.enragedCooldown = enragedCooldown;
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

        int damage = nextIsFang ? fangDamage : clawDamage;
        if (damage > 0) {
            player.takeDamage(damage);
        }
        nextIsFang = !nextIsFang;
        cooldownRemaining = enemy.getHp() <= ENRAGE_HP ? enragedCooldown : calmCooldown;
    }
}
