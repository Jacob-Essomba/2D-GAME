package com.twodgame.view.sprites;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

/**
 * Bande 8 directions idle : une ligne, N colonnes de cellules carrées.
 */
public class DirectionalSheet implements Disposable {

    private final Texture texture;
    private final TextureRegion[] frames;
    private final float cellWidth;
    private final float cellHeight;

    public DirectionalSheet(Texture texture, int cellWidth, int cellHeight, int columns) {
        this.texture = texture;
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;
        this.frames = new TextureRegion[columns];
        for (int i = 0; i < columns; i++) {
            frames[i] = new TextureRegion(texture, i * cellWidth, 0, cellWidth, cellHeight);
        }
    }

    public void drawCentered(SpriteBatch batch, float centerX, float centerY, int directionIndex) {
        drawCentered(batch, centerX, centerY, directionIndex, 1f, 1f);
    }

    public void drawCentered(
            SpriteBatch batch,
            float centerX,
            float centerY,
            int directionIndex,
            float scale,
            float alpha
    ) {
        drawCentered(batch, centerX, centerY, directionIndex, scale, alpha, 0f, 1f, 1f, 0f);
    }

    public void drawCentered(
            SpriteBatch batch,
            float centerX,
            float centerY,
            int directionIndex,
            float scale,
            float alpha,
            float bobOffsetY,
            float scaleXFactor,
            float scaleYFactor,
            float tiltDegrees
    ) {
        int index = Math.floorMod(directionIndex, frames.length);
        TextureRegion frame = frames[index];
        float w = cellWidth * scale;
        float h = cellHeight * scale;
        float x = centerX - w * 0.5f;
        float y = centerY - h * 0.5f + bobOffsetY;
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(frame, x, y, w * 0.5f, h * 0.22f, w, h, scaleXFactor, scaleYFactor, tiltDegrees);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    public float getCellWidth() {
        return cellWidth;
    }

    public float getCellHeight() {
        return cellHeight;
    }

    @Override
    public void dispose() {
        texture.dispose();
    }
}
