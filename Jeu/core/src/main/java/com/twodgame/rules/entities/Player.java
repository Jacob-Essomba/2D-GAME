package com.twodgame.rules.entities;

import com.twodgame.rules.combat.Attack;
import com.twodgame.rules.input.PlayerInput;
import com.twodgame.rules.items.Sword;
import com.twodgame.rules.world.WorldQuery;

/**
 * Fille de Combatant : le voyageur qu'on dirige.
 * Il ne lit pas le clavier : il reçoit un PlayerInput.
 * L'épée s'équipe au contact ; une potion se consomme au sol.
 */
public class Player extends Combatant {

    public static final int DEFAULT_MAX_HP = 4;
    public static final float DEFAULT_SPEED = 90f;
    public static final float ATTACK_COOLDOWN_SECONDS = 0.4f;

    private final float speedPixelsPerSecond;
    private PlayerInput input;
    private WorldQuery world;
    private Sword equippedSword;
    private boolean swordJustEquipped;
    private float facingX = 1f;
    private float facingY = 0f;
    private float attackCooldownRemaining;
    private Attack pendingAttack;

    public Player(float x, float y) {
        this(x, y, 16f, 16f, DEFAULT_MAX_HP, DEFAULT_SPEED);
    }

    public Player(float x, float y, float width, float height, int maxHp, float speedPixelsPerSecond) {
        super(x, y, width, height, maxHp);
        this.speedPixelsPerSecond = speedPixelsPerSecond;
    }

    public void setInput(PlayerInput input) {
        this.input = input;
    }

    public void setWorld(WorldQuery world) {
        this.world = world;
    }

    public void equipSword(Sword sword) {
        this.equippedSword = sword;
        this.swordJustEquipped = true;
    }

    public boolean hasSword() {
        return equippedSword != null;
    }

    /** true une seule fois après l'équipement (pour la quête). */
    public boolean pollSwordEquipped() {
        boolean value = swordJustEquipped;
        swordJustEquipped = false;
        return value;
    }

    /**
     * Dégâts du prochain coup. Sans épée : 0 (attaquer ne fait rien).
     */
    public int attackDamage() {
        return hasSword() ? Sword.DAMAGE : 0;
    }

    public float getFacingX() {
        return facingX;
    }

    public float getFacingY() {
        return facingY;
    }

    public void setFacing(float facingX, float facingY) {
        this.facingX = facingX;
        this.facingY = facingY;
    }

    /**
     * Récupère le coup lancé ce frame (une seule fois), ou null.
     */
    public Attack pollAttack() {
        Attack attack = pendingAttack;
        pendingAttack = null;
        return attack;
    }

    @Override
    public void update(float deltaSeconds) {
        tickInvincibility(deltaSeconds);
        if (attackCooldownRemaining > 0f) {
            attackCooldownRemaining = Math.max(0f, attackCooldownRemaining - deltaSeconds);
        }

        if (input == null || isDead()) {
            return;
        }

        float dx = input.moveX();
        float dy = input.moveY();

        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length > 1f) {
            dx /= length;
            dy /= length;
        }

        if (length > 0.01f) {
            facingX = dx;
            facingY = dy;
        }

        float stepX = dx * speedPixelsPerSecond * deltaSeconds;
        float stepY = dy * speedPixelsPerSecond * deltaSeconds;
        tryMove(stepX, 0f);
        tryMove(0f, stepY);

        if (input.wantsAttack()) {
            tryStartAttack();
        }
    }

    private void tryMove(float dx, float dy) {
        float nx = x + dx;
        float ny = y + dy;
        if (world != null && world.blocked(nx, ny, width, height)) {
            return;
        }
        x = nx;
        y = ny;
    }

    private void tryStartAttack() {
        if (!hasSword() || attackCooldownRemaining > 0f || pendingAttack != null) {
            return;
        }
        attackCooldownRemaining = ATTACK_COOLDOWN_SECONDS;

        float cx = x + width * 0.5f + facingX * 16f;
        float cy = y + height * 0.5f + facingY * 16f;
        float hitX = cx - Attack.HITBOX_SIZE * 0.5f;
        float hitY = cy - Attack.HITBOX_SIZE * 0.5f;
        pendingAttack = new Attack(
                hitX,
                hitY,
                Attack.HITBOX_SIZE,
                Attack.HITBOX_SIZE,
                Sword.DAMAGE,
                Attack.ACTIVE_SECONDS
        );
    }
}
