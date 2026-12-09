package com.twodgame.rules.input;

/**
 * Actions du joueur, sans connaître une touche précise.
 */
public enum GameAction {
    MOVE_LEFT("Gauche"),
    MOVE_RIGHT("Droite"),
    MOVE_UP("Haut"),
    MOVE_DOWN("Bas"),
    ATTACK("Attaquer"),
    INTERACT("Interagir"),
    PAUSE("Pause"),
    CONFIRM("Valider");

    private final String label;

    GameAction(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
