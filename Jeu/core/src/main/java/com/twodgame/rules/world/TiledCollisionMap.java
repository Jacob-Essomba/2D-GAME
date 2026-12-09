package com.twodgame.rules.world;

import com.twodgame.rules.entities.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Collisions lues depuis le calque Tiled "collisions" (+ bords de la carte).
 * Pas d'import LibGDX : la vue remplit les rectangles.
 */
public class TiledCollisionMap implements WorldQuery {

    public static final class Rect {
        public final float x;
        public final float y;
        public final float width;
        public final float height;

        public Rect(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    private final float mapWidth;
    private final float mapHeight;
    private final List<Rect> blockers = new ArrayList<>();
    private Player player;

    public TiledCollisionMap(float mapWidth, float mapHeight) {
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public void addBlocker(float x, float y, float width, float height) {
        blockers.add(new Rect(x, y, width, height));
    }

    public float getMapWidth() {
        return mapWidth;
    }

    public float getMapHeight() {
        return mapHeight;
    }

    @Override
    public Player player() {
        return player;
    }

    @Override
    public boolean blocked(float x, float y, float w, float h) {
        if (x < 0f || y < 0f || x + w > mapWidth || y + h > mapHeight) {
            return true;
        }
        for (Rect r : blockers) {
            if (x < r.x + r.width && x + w > r.x && y < r.y + r.height && y + h > r.y) {
                return true;
            }
        }
        return false;
    }
}
