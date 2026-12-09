package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.WorldQuery;

/** Poursuit le joueur dès qu'il est assez près, en gardant une distance de combat. */
public class Chase implements MovementStrategy {

    public static final float DEFAULT_STOP_DISTANCE = 18f;

    private final float sightRange;
    private final float speedPixelsPerSecond;
    private final float stopDistance;

    public Chase(float sightRange, float speedPixelsPerSecond) {
        this(sightRange, speedPixelsPerSecond, DEFAULT_STOP_DISTANCE);
    }

    public Chase(float sightRange, float speedPixelsPerSecond, float stopDistance) {
        this.sightRange = sightRange;
        this.speedPixelsPerSecond = speedPixelsPerSecond;
        this.stopDistance = stopDistance;
    }

    @Override
    public void update(Enemy enemy, WorldQuery world, float deltaSeconds) {
        Player player = world.player();
        if (player == null || player.isDead()) {
            return;
        }

        float dx = centerX(player) - centerX(enemy);
        float dy = centerY(player) - centerY(enemy);
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        if (distance > sightRange || distance <= stopDistance || distance < 0.01f) {
            return;
        }

        dx /= distance;
        dy /= distance;
        float stepX = dx * speedPixelsPerSecond * deltaSeconds;
        float stepY = dy * speedPixelsPerSecond * deltaSeconds;
        tryMove(enemy, world, stepX, 0f);
        tryMove(enemy, world, 0f, stepY);
    }

    static float centerX(com.twodgame.rules.entities.Entity e) {
        return e.getX() + e.getWidth() * 0.5f;
    }

    static float centerY(com.twodgame.rules.entities.Entity e) {
        return e.getY() + e.getHeight() * 0.5f;
    }

    static void tryMove(Enemy enemy, WorldQuery world, float dx, float dy) {
        float nx = enemy.getX() + dx;
        float ny = enemy.getY() + dy;
        if (!world.blocked(nx, ny, enemy.getWidth(), enemy.getHeight())) {
            enemy.setPosition(nx, ny);
        }
    }
}
