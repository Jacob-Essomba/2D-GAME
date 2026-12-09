package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.LittleGirl;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.WorldQuery;

/** Elle suit le voyageur. */
public final class FollowingHero implements GirlState {

    private final Follow follow = new Follow(85f, 22f);

    @Override
    public void update(LittleGirl girl, WorldQuery world, float deltaSeconds) {
        follow.update(girl, world, deltaSeconds);
    }

    @Override
    public boolean canInteract() {
        return false;
    }

    @Override
    public GirlState onInteract(LittleGirl girl, Player player) {
        return this;
    }
}
