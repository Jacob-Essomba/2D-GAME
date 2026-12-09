package com.twodgame.rules.entities;

import com.twodgame.rules.behavior.GirlState;
import com.twodgame.rules.behavior.HiddenInTree;
import com.twodgame.rules.world.WorldQuery;

/**
 * Petite fille : pas un Combatant (intouchable).
 * États : cachée dans l'arbre, puis elle suit.
 */
public class LittleGirl extends Npc {

    private GirlState state = new HiddenInTree();
    private WorldQuery world;
    private boolean justRevealed;

    public LittleGirl(float x, float y) {
        super(x, y, 14f, 14f);
    }

    public void setWorld(WorldQuery world) {
        this.world = world;
    }

    public boolean isHidden() {
        return state instanceof HiddenInTree;
    }

    public boolean pollJustRevealed() {
        boolean value = justRevealed;
        justRevealed = false;
        return value;
    }

    public static final float AUTO_REVEAL_RANGE = 32f;
    public static final float INTERACT_RANGE = 42f;

    @Override
    public void update(float deltaSeconds) {
        if (!active || world == null) {
            return;
        }
        if (state.canInteract() && world.player() != null && isNear(world.player(), AUTO_REVEAL_RANGE)) {
            tryInteract(world.player());
        }
        state.update(this, world, deltaSeconds);
    }

    @Override
    public boolean tryInteract(Player player) {
        if (!active || !state.canInteract() || !isNear(player, INTERACT_RANGE)) {
            return false;
        }
        GirlState next = state.onInteract(this, player);
        if (next != state) {
            state = next;
            justRevealed = true;
            return true;
        }
        return false;
    }
}
