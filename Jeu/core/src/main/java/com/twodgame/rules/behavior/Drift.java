package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.world.WorldQuery;

import java.util.Random;

/** Errance lente : ne poursuit pas le joueur. */
public class Drift implements MovementStrategy {

    private final float speedPixelsPerSecond;
    private final float changeDirectionEverySeconds;
    private final Random random = new Random();

    private float dirX = 1f;
    private float dirY = 0f;
    private float timeUntilChange;

    public Drift(float speedPixelsPerSecond, float changeDirectionEverySeconds) {
        this.speedPixelsPerSecond = speedPixelsPerSecond;
        this.changeDirectionEverySeconds = changeDirectionEverySeconds;
        pickDirection();
    }

    @Override
    public void update(Enemy enemy, WorldQuery world, float deltaSeconds) {
        timeUntilChange -= deltaSeconds;
        if (timeUntilChange <= 0f) {
            pickDirection();
        }

        float stepX = dirX * speedPixelsPerSecond * deltaSeconds;
        float stepY = dirY * speedPixelsPerSecond * deltaSeconds;
        float nx = enemy.getX() + stepX;
        float ny = enemy.getY() + stepY;

        if (world.blocked(nx, ny, enemy.getWidth(), enemy.getHeight())) {
            pickDirection();
            return;
        }
        enemy.setPosition(nx, ny);
    }

    private void pickDirection() {
        float angle = random.nextFloat() * (float) (Math.PI * 2.0);
        dirX = (float) Math.cos(angle);
        dirY = (float) Math.sin(angle);
        timeUntilChange = changeDirectionEverySeconds * (0.6f + random.nextFloat() * 0.8f);
    }
}
