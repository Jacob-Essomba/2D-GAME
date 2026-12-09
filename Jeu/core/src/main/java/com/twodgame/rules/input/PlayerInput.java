package com.twodgame.rules.input;

/**
 * Ce que le joueur veut faire, sans connaître le clavier.
 * L'écran traduira les touches réelles vers ces actions.
 */
public interface PlayerInput {

    /** -1 gauche, 0 rien, +1 droite */
    float moveX();

    /** -1 bas, 0 rien, +1 haut */
    float moveY();

    /** true seulement au moment où le joueur demande d'attaquer (pas en maintien) */
    boolean wantsAttack();

    /** true au moment où le joueur veut parler / interagir */
    boolean wantsInteract();

    /** true au moment où le joueur ouvre / ferme la pause */
    boolean wantsPause();

    /** true pour valider (écran titre, menus) — souvent Entrée */
    boolean wantsConfirm();
}
