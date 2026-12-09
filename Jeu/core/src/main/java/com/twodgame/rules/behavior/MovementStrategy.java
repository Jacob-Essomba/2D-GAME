package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.Enemy;
import com.twodgame.rules.world.WorldQuery;

/** Façon de se déplacer d'une bête (Strategy). */
public interface MovementStrategy {

    void update(Enemy enemy, WorldQuery world, float deltaSeconds);
}
