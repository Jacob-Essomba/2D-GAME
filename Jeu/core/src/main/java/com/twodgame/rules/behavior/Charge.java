package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.WorldQuery;

/**
 * Charge en ligne droite vers le joueur.
 * Contre un obstacle : s'étourdit un moment.
 */
public class Charge implements MovementStrategy {

    private final float detectRange;
    private final float speedPixelsPerSecond;
    private final float stunSeconds;

    private boolean charging;
    private float dirX;
    private float dirY;
    private float stunRemaining;

    public Charge(float detectRange, float speedPixelsPerSecond, float stunSeconds) {
        this.detectRange = detectRange;
        this.speedPixelsPerSecond = speedPixelsPerSecond;
        this.stunSeconds = stunSeconds;
    }

    public boolean isCharging() {
        return charging;
    }

    @Override
    public void update(Enemy enemy, WorldQuery world, float deltaSeconds) {
        enemy.setCharging(false);

        if (stunRemaining > 0f) {
            stunRemaining -= deltaSeconds;
            return;
        }

        Player player = world.player();
        if (player == null || player.isDead()) {
            charging = false;
            return;
        }

        if (!charging) {
            float dx = Chase.centerX(player) - Chase.centerX(enemy);
            float dy = Chase.centerY(player) - Chase.centerY(enemy);
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            if (distance > detectRange || distance < 0.01f) {
                return;
            }
            dirX = dx / distance;
            dirY = dy / distance;
            charging = true;
        }

        enemy.setCharging(true);
        float stepX = dirX * speedPixelsPerSecond * deltaSeconds;
        float stepY = dirY * speedPixelsPerSecond * deltaSeconds;
        float nx = enemy.getX() + stepX;
        float ny = enemy.getY() + stepY;

        if (world.blocked(nx, ny, enemy.getWidth(), enemy.getHeight())) {
            charging = false;
            enemy.setCharging(false);
            stunRemaining = stunSeconds;
            return;
        }

        enemy.setPosition(nx, ny);
        if (enemy.overlaps(player)) {
            // Garde charging=true sur cette frame pour que BodyContact s'applique,
            // puis marque un léger temps d'arrêt pour éviter de rester collé au héros.
            charging = false;
            stunRemaining = stunSeconds * 0.75f;
        }
    }
}
