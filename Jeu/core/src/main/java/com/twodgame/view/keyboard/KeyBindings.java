package com.twodgame.view.keyboard;

import com.badlogic.gdx.Input;
import com.twodgame.rules.input.ControlPreset;
import com.twodgame.rules.input.GameAction;

import java.util.EnumMap;
import java.util.Map;

/**
 * Associe chaque {@link GameAction} à un code touche LibGDX.
 * Sur clavier AZERTY, LibGDX lit surtout la <em>position</em> des touches
 * (comme un QWERTY) : le préréglage ZQSD utilise donc W/A/S/D en interne
 * pour que les touches marquées Z/Q/S/D bougent correctement.
 */
public class KeyBindings {

    private final EnumMap<GameAction, Integer> keys = new EnumMap<>(GameAction.class);
    private ControlPreset preset = ControlPreset.ZQSD;

    public KeyBindings() {
        applyPreset(ControlPreset.ZQSD);
    }

    public ControlPreset getPreset() {
        return preset;
    }

    public void applyPreset(ControlPreset preset) {
        this.preset = preset;
        keys.put(GameAction.ATTACK, Input.Keys.SPACE);
        keys.put(GameAction.INTERACT, Input.Keys.E);
        keys.put(GameAction.PAUSE, Input.Keys.ESCAPE);
        keys.put(GameAction.CONFIRM, Input.Keys.ENTER);
        switch (preset) {
            case ARROWS -> {
                keys.put(GameAction.MOVE_LEFT, Input.Keys.LEFT);
                keys.put(GameAction.MOVE_RIGHT, Input.Keys.RIGHT);
                keys.put(GameAction.MOVE_UP, Input.Keys.UP);
                keys.put(GameAction.MOVE_DOWN, Input.Keys.DOWN);
            }
            case ZQSD -> {
                // Disposition demandée : Z haut, W bas, Q gauche, S droite.
                // Sur AZERTY, LibGDX lit la position : Z→W, W→Z, Q→A, S→S.
                keys.put(GameAction.MOVE_UP, Input.Keys.W);
                keys.put(GameAction.MOVE_DOWN, Input.Keys.Z);
                keys.put(GameAction.MOVE_LEFT, Input.Keys.A);
                keys.put(GameAction.MOVE_RIGHT, Input.Keys.S);
            }
        }
    }

    public int keyCode(GameAction action) {
        Integer code = keys.get(action);
        return code == null ? Input.Keys.UNKNOWN : code;
    }

    public void rebind(GameAction action, int keyCode) {
        if (action == null || keyCode == Input.Keys.UNKNOWN) {
            return;
        }
        for (Map.Entry<GameAction, Integer> entry : keys.entrySet()) {
            if (entry.getValue() == keyCode && entry.getKey() != action) {
                entry.setValue(Input.Keys.UNKNOWN);
            }
        }
        keys.put(action, keyCode);
    }

    /** Nom affiché au joueur (ZQSD AZERTY : on montre Z/Q/S/D, pas W/A/S/D). */
    public String keyName(GameAction action) {
        if (preset == ControlPreset.ZQSD) {
            String azerty = switch (action) {
                case MOVE_UP -> "Z";
                case MOVE_DOWN -> "W";
                case MOVE_LEFT -> "Q";
                case MOVE_RIGHT -> "S";
                default -> null;
            };
            if (azerty != null) {
                return azerty;
            }
        }
        int code = keyCode(action);
        if (code == Input.Keys.UNKNOWN) {
            return "?";
        }
        String name = Input.Keys.toString(code);
        return name == null ? "?" : name;
    }

    public GameAction[] rebindableActions() {
        return new GameAction[]{
                GameAction.MOVE_UP,
                GameAction.MOVE_LEFT,
                GameAction.MOVE_DOWN,
                GameAction.MOVE_RIGHT,
                GameAction.ATTACK,
                GameAction.INTERACT,
                GameAction.PAUSE
        };
    }
}
