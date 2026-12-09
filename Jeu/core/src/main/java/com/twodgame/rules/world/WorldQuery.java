package com.twodgame.rules.world;

import com.twodgame.rules.entities.Player;

/**
 * Ce qu'une stratégie a le droit de savoir sur le monde :
 * où est le joueur, et si une case bloque.
 */
public interface WorldQuery {

    Player player();

    boolean blocked(float x, float y, float width, float height);
}
