package com.twodgame.view.map;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.twodgame.rules.world.TiledCollisionMap;

import java.util.ArrayList;
import java.util.List;

/**
 * Charge et dessine une carte Tiled.
 * Remplit aussi une {@link TiledCollisionMap} pour les règles.
 */
public class TiledMapView implements Disposable {

    public static final String ACTE1_PATH = "map/acte1-le-hameau.tmx";
    public static final String ACTE2_PATH = "map/acte2-fin-apres-midi-carte.tmx";
    public static final String ACTE3_PATH = "map/acte3-crepuscule-foret.tmx";
    public static final String ACTE4_PATH = "map/acte4-boss-final-retour.tmx";

    /** Fenêtre visible quand la caméra suit le héros (même taille que le hameau). */
    public static final float VIEW_WIDTH = 480f;
    public static final float VIEW_HEIGHT = 320f;

    private static final float TRIGGER_WIDTH = 28f;
    private static final float TRIGGER_HEIGHT = 36f;

    public enum CameraMode {
        FIXED,
        FOLLOW
    }

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final TiledCollisionMap collisions;
    private final CameraMode cameraMode;
    private final float mapPixelWidth;
    private final float mapPixelHeight;

    public TiledMapView(String mapPath, CameraMode cameraMode) {
        this.cameraMode = cameraMode;
        map = new TmxMapLoader().load(mapPath);
        int tileW = map.getProperties().get("tilewidth", Integer.class);
        int tileH = map.getProperties().get("tileheight", Integer.class);
        int width = map.getProperties().get("width", Integer.class);
        int height = map.getProperties().get("height", Integer.class);
        mapPixelWidth = width * tileW;
        mapPixelHeight = height * tileH;

        collisions = new TiledCollisionMap(mapPixelWidth, mapPixelHeight);
        loadCollisions();

        camera = new OrthographicCamera();
        if (cameraMode == CameraMode.FIXED) {
            viewport = new FitViewport(mapPixelWidth, mapPixelHeight, camera);
            camera.position.set(mapPixelWidth * 0.5f, mapPixelHeight * 0.5f, 0f);
        } else {
            viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
            camera.position.set(VIEW_WIDTH * 0.5f, VIEW_HEIGHT * 0.5f, 0f);
        }
        camera.update();

        renderer = new OrthogonalTiledMapRenderer(map, 1f);
    }

    private void loadCollisions() {
        MapLayer layer = map.getLayers().get("collisions");
        if (layer == null) {
            return;
        }
        MapObjects objects = layer.getObjects();
        for (MapObject object : objects) {
            if (object instanceof RectangleMapObject rectObject) {
                Rectangle r = rectObject.getRectangle();
                collisions.addBlocker(r.x, r.y, r.width, r.height);
            }
        }
    }

    public TiledCollisionMap getCollisions() {
        return collisions;
    }

    public CameraMode getCameraMode() {
        return cameraMode;
    }

    public float getMapPixelWidth() {
        return mapPixelWidth;
    }

    public float getMapPixelHeight() {
        return mapPixelHeight;
    }

    public OrthographicCamera getCamera() {
        return camera;
    }

    public Viewport getViewport() {
        return viewport;
    }

    /** Position d'un point nommé dans le calque "entites", ou null. */
    public Vector2 findPoint(String name) {
        List<Vector2> all = findAllPoints(name);
        return all.isEmpty() ? null : all.get(0);
    }

    /** Toutes les positions d'un même nom (ex. plusieurs spawn_ennemi). */
    public List<Vector2> findAllPoints(String name) {
        List<Vector2> result = new ArrayList<>();
        MapLayer layer = map.getLayers().get("entites");
        if (layer == null) {
            return result;
        }
        for (MapObject object : layer.getObjects()) {
            if (!name.equals(object.getName())) {
                continue;
            }
            result.add(readPosition(object));
        }
        return result;
    }

    /**
     * Le rectangle du joueur touche-t-il un déclencheur nommé (sortie, etc.) ?
     */
    public boolean overlapsTrigger(String name, float x, float y, float w, float h) {
        MapLayer layer = map.getLayers().get("entites");
        if (layer == null) {
            return false;
        }
        for (MapObject object : layer.getObjects()) {
            if (!name.equals(object.getName())) {
                continue;
            }
            Rectangle trigger = triggerBounds(object);
            if (x < trigger.x + trigger.width
                    && x + w > trigger.x
                    && y < trigger.y + trigger.height
                    && y + h > trigger.y) {
                return true;
            }
        }
        return false;
    }

    private static Vector2 readPosition(MapObject object) {
        if (object instanceof RectangleMapObject rectObject) {
            Rectangle r = rectObject.getRectangle();
            return new Vector2(r.x, r.y);
        }
        float px = object.getProperties().get("x", Float.class);
        float py = object.getProperties().get("y", Float.class);
        return new Vector2(px, py);
    }

    private static Rectangle triggerBounds(MapObject object) {
        if (object instanceof RectangleMapObject rectObject) {
            Rectangle r = rectObject.getRectangle();
            if (r.width >= 8f && r.height >= 8f) {
                return new Rectangle(r.x, r.y, r.width, r.height);
            }
            return new Rectangle(
                    r.x - TRIGGER_WIDTH * 0.25f,
                    r.y - TRIGGER_HEIGHT * 0.25f,
                    Math.max(r.width, TRIGGER_WIDTH),
                    Math.max(r.height, TRIGGER_HEIGHT)
            );
        }
        float px = object.getProperties().get("x", Float.class);
        float py = object.getProperties().get("y", Float.class);
        return new Rectangle(
                px - TRIGGER_WIDTH * 0.25f,
                py - TRIGGER_HEIGHT * 0.25f,
                TRIGGER_WIDTH,
                TRIGGER_HEIGHT
        );
    }

    /** Centre la caméra sur une cible, sans sortir de la carte (mode FOLLOW). */
    public void follow(float targetX, float targetY) {
        if (cameraMode != CameraMode.FOLLOW) {
            return;
        }
        float viewW = viewport.getWorldWidth();
        float viewH = viewport.getWorldHeight();
        float halfW = viewW * 0.5f;
        float halfH = viewH * 0.5f;

        float camX;
        float camY;
        if (mapPixelWidth <= viewW) {
            camX = mapPixelWidth * 0.5f;
        } else {
            camX = MathUtils.clamp(targetX, halfW, mapPixelWidth - halfW);
        }
        if (mapPixelHeight <= viewH) {
            camY = mapPixelHeight * 0.5f;
        } else {
            camY = MathUtils.clamp(targetY, halfH, mapPixelHeight - halfH);
        }
        camera.position.set(camX, camY, 0f);
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
        if (cameraMode == CameraMode.FIXED) {
            camera.position.set(mapPixelWidth * 0.5f, mapPixelHeight * 0.5f, 0f);
            camera.update();
        }
    }

    public void render() {
        viewport.apply();
        camera.update();
        renderer.setView(camera);
        renderer.render();
    }

    @Override
    public void dispose() {
        renderer.dispose();
        map.dispose();
    }
}
