package com.twodgame.rules.items;

import com.twodgame.rules.entities.Player;

/**
 * Épée : s'équipe directement sur le voyageur.
 * Sans elle, attaquer ne fait rien.
 */
public class Sword extends Item {

    public static final int DAMAGE = 2;

    @Override
    public boolean tryGive(Player player) {
        player.equipSword(this);
        return true;
    }
}
