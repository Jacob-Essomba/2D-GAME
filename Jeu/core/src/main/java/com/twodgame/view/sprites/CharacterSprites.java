package com.twodgame.view.sprites;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.twodgame.rules.entities.EnemyType;

/**
 * Charge les sheets personnages (PNG locaux, pas le chemin du JSON DA).
 */
public class CharacterSprites implements Disposable {

    private static final String SWORD_PATH = "characters/sword/sword.png";

    private final DirectionalSheet hero;
    private final DirectionalSheet shepherdess;
    private final DirectionalSheet littleGirl;
    private final DirectionalSheet wolf;
    private final DirectionalSheet boar;
    private final DirectionalSheet wisp;
    private final DirectionalSheet bear;
    private final DirectionalSheet boss;
    private final Texture sword;

    public CharacterSprites() {
        hero = load("characters/jeune_hero/jeune_hero.png", 32, 32, 8);
        shepherdess = load("characters/bergere/bergere.png", 32, 32, 8);
        littleGirl = load("characters/little_girl/little_girl.png", 24, 24, 8);
        wolf = load("characters/loup_gris/loup_gris.png", 40, 40, 8);
        boar = load("characters/sanglier/sanglier.png", 40, 40, 8);
        wisp = load("characters/feu_follet/feu_follet.png", 24, 24, 8);
        boss = load("characters/boss_final/boss_final.png", 64, 64, 8);
        bear = load("characters/ours/ours.png", 48, 48, 8);
        sword = loadTexture(SWORD_PATH);
    }

    private static DirectionalSheet load(String path, int cellW, int cellH, int columns) {
        Texture texture = loadTexture(path);
        return texture == null ? null : new DirectionalSheet(texture, cellW, cellH, columns);
    }

    private static Texture loadTexture(String path) {
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.error("CharacterSprites", "Sprite manquant: " + path);
            return null;
        }
        Texture texture = new Texture(Gdx.files.internal(path));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return texture;
    }

    public DirectionalSheet hero() {
        return hero;
    }

    public DirectionalSheet shepherdess() {
        return shepherdess;
    }

    public DirectionalSheet littleGirl() {
        return littleGirl;
    }

    public Texture sword() {
        return sword;
    }

    public DirectionalSheet forEnemy(EnemyType type) {
        return switch (type) {
            case WOLF -> wolf;
            case BOAR -> boar;
            case WISP -> wisp;
            case MONSTER -> boss;
            case BEAR -> bear;
        };
    }

    @Override
    public void dispose() {
        disposeSheet(hero);
        disposeSheet(shepherdess);
        disposeSheet(littleGirl);
        disposeSheet(wolf);
        disposeSheet(boar);
        disposeSheet(wisp);
        disposeSheet(boss);
        disposeSheet(bear);
        if (sword != null) {
            sword.dispose();
        }
    }

    private static void disposeSheet(DirectionalSheet sheet) {
        if (sheet != null) {
            sheet.dispose();
        }
    }
}
