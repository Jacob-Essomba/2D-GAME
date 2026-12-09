package com.twodgame.rules.entities;

/** Quelqu'un ou quelque chose avec qui on parle / interagit (touche E). */
public interface Interactable {

    boolean tryInteract(Player player);
}
