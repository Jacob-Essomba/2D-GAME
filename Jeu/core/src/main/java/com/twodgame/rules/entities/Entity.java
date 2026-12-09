package com.twodgame.rules.entities;

/**
 * Mère de tout ce qui a une place dans le monde.
 * On ne crée jamais une Entity toute seule : on crée un Joueur, une bête, etc.
 * Pas d'affichage ici : dessiner, c'est le rôle de l'écran.
 */
public abstract class Entity {

    protected float x;
    protected float y;
    protected float width;
    protected float height;
    protected boolean active = true;

    protected Entity(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /** Appelé à chaque image du jeu. Les filles décident quoi faire. */
    public abstract void update(float deltaSeconds);

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void moveBy(float dx, float dy) {
        this.x += dx;
        this.y += dy;
    }

    /** Deux rectangles se touchent-ils ? */
    public boolean overlaps(Entity other) {
        if (other == null) {
            return false;
        }
        return x < other.x + other.width
                && x + width > other.x
                && y < other.y + other.height
                && y + height > other.y;
    }
}
