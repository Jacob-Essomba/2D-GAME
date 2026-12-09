package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.world.WorldQuery;

/** Façon de blesser le joueur (Strategy). */
public interface AttackPattern {

    void update(Enemy enemy, WorldQuery world, float deltaSeconds);
}
