package com.twodgame.rules.items;

import com.twodgame.rules.entities.Player;

/**
 * Règle d'un objet.
 * Chaque fille décide ce qui se passe au contact (équiper, soigner…).
 */
public abstract class Item {

    /**
     * Essaie de donner l'effet au joueur.
     *
     * @return true si l'objet au sol doit disparaître
     */
    public abstract boolean tryGive(Player player);
}
