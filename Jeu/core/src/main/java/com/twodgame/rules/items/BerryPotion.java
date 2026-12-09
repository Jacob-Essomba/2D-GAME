package com.twodgame.rules.items;

import com.twodgame.rules.entities.Player;

/**
 * Potion de baies : +1 PV au contact, seulement si le joueur n'est pas déjà plein.
 */
public class BerryPotion extends Item {

    public static final int HEAL_AMOUNT = 1;

    @Override
    public boolean tryGive(Player player) {
        if (player.getHp() >= player.getMaxHp()) {
            return false;
        }
        player.heal(HEAL_AMOUNT);
        return true;
    }
}
