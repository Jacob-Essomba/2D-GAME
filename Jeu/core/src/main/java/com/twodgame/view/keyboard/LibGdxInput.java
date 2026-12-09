package com.twodgame.view.keyboard;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.twodgame.rules.input.GameAction;
import com.twodgame.rules.input.PlayerInput;

/**
 * Traduit le clavier LibGDX en actions du jeu via {@link KeyBindings}.
 * Les flèches directionnelles marchent toujours en plus du préréglage lettres.
 */
public class LibGdxInput implements PlayerInput {

    private final KeyBindings bindings;
    private boolean movementEnabled = true;
    private boolean gameplayEnabled = true;

    public LibGdxInput(KeyBindings bindings) {
        this.bindings = bindings;
    }

    public KeyBindings getBindings() {
        return bindings;
    }

    /** Pendant l'intro / dialogue : pas de déplacement. */
    public void setMovementEnabled(boolean movementEnabled) {
        this.movementEnabled = movementEnabled;
    }

    /** En pause / titre : pas d'attaque ni d'interact gameplay. */
    public void setGameplayEnabled(boolean gameplayEnabled) {
        this.gameplayEnabled = gameplayEnabled;
    }

    @Override
    public float moveX() {
        if (!movementEnabled || !gameplayEnabled) {
            return 0f;
        }
        float x = 0f;
        if (isBound(GameAction.MOVE_LEFT) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            x -= 1f;
        }
        if (isBound(GameAction.MOVE_RIGHT) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            x += 1f;
        }
        return x;
    }

    @Override
    public float moveY() {
        if (!movementEnabled || !gameplayEnabled) {
            return 0f;
        }
        float y = 0f;
        if (isBound(GameAction.MOVE_DOWN) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            y -= 1f;
        }
        if (isBound(GameAction.MOVE_UP) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            y += 1f;
        }
        return y;
    }

    @Override
    public boolean wantsAttack() {
        return gameplayEnabled && isJustPressed(GameAction.ATTACK);
    }

    @Override
    public boolean wantsInteract() {
        return gameplayEnabled && isJustPressed(GameAction.INTERACT);
    }

    @Override
    public boolean wantsPause() {
        return isJustPressed(GameAction.PAUSE);
    }

    @Override
    public boolean wantsConfirm() {
        return isJustPressed(GameAction.CONFIRM);
    }

    private boolean isBound(GameAction action) {
        int code = bindings.keyCode(action);
        return code >= 0 && Gdx.input.isKeyPressed(code);
    }

    private boolean isJustPressed(GameAction action) {
        int code = bindings.keyCode(action);
        return code >= 0 && Gdx.input.isKeyJustPressed(code);
    }
}
