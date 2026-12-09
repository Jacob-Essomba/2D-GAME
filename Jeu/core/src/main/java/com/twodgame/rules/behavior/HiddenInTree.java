package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.LittleGirl;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.WorldQuery;

/** Cachée : immobile, on peut lui parler pour la révéler. */
public final class HiddenInTree implements GirlState {

    @Override
    public void update(LittleGirl girl, WorldQuery world, float deltaSeconds) {
        // immobile
    }

    @Override
    public boolean canInteract() {
        return true;
    }

    @Override
    public GirlState onInteract(LittleGirl girl, Player player) {
        return new FollowingHero();
    }
}
