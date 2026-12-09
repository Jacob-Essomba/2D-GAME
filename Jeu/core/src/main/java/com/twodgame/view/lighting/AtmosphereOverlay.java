package com.twodgame.view.lighting;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.List;

/**
 * Voile sombre + halos par-dessus le monde.
 * Affichage seulement : la quête / les PV ne passent pas par ici.
 */
public class AtmosphereOverlay {

    private final ShapeRenderer shapes;

    public AtmosphereOverlay(ShapeRenderer shapes) {
        this.shapes = shapes;
    }

    public void render(OrthographicCamera camera, AtmosphereMood mood, List<LightSpot> lights) {
        if (camera == null || mood == null) {
            return;
        }

        float viewW = camera.viewportWidth * camera.zoom;
        float viewH = camera.viewportHeight * camera.zoom;
        float x = camera.position.x - viewW * 0.5f;
        float y = camera.position.y - viewH * 0.5f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(mood.veilR, mood.veilG, mood.veilB, mood.veilAlpha);
        shapes.rect(x, y, viewW, viewH);
        shapes.end();

        if (lights == null || lights.isEmpty() || mood == AtmosphereMood.DAY) {
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            return;
        }

        // Halos additifs : on « allume » par-dessus le voile.
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (LightSpot light : lights) {
            drawHalo(light);
        }
        shapes.end();
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    private void drawHalo(LightSpot light) {
        for (int ring = 4; ring >= 1; ring--) {
            float t = ring / 4f;
            float alpha = light.strength * 0.10f * t;
            shapes.setColor(light.r, light.g, light.b, alpha);
            shapes.circle(light.x, light.y, light.radius * t, 28);
        }
    }
}
