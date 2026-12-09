package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.Entity;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.WorldQuery;

/** Suit le joueur en gardant une distance. */
public class Follow {

    private final float speedPixelsPerSecond;
    private final float stopDistance;

    public Follow(float speedPixelsPerSecond, float stopDistance) {
        this.speedPixelsPerSecond = speedPixelsPerSecond;
        this.stopDistance = stopDistance;
    }

    public void update(Entity follower, WorldQuery world, float deltaSeconds) {
        Player player = world.player();
        if (player == null || player.isDead() || follower == null) {
            return;
        }

        float dx = Chase.centerX(player) - Chase.centerX(follower);
        float dy = Chase.centerY(player) - Chase.centerY(follower);
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        if (distance <= stopDistance || distance < 0.01f) {
            return;
        }

        dx /= distance;
        dy /= distance;
        float stepX = dx * speedPixelsPerSecond * deltaSeconds;
        float stepY = dy * speedPixelsPerSecond * deltaSeconds;
        tryMove(follower, world, stepX, 0f);
        tryMove(follower, world, 0f, stepY);
    }

    private static void tryMove(Entity follower, WorldQuery world, float dx, float dy) {
        float nx = follower.getX() + dx;
        float ny = follower.getY() + dy;
        if (!world.blocked(nx, ny, follower.getWidth(), follower.getHeight())) {
            follower.setPosition(nx, ny);
        }
    }
}
