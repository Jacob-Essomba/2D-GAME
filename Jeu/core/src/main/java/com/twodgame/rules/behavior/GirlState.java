package com.twodgame.rules.behavior;

import com.twodgame.rules.entities.LittleGirl;
import com.twodgame.rules.entities.Player;
import com.twodgame.rules.world.WorldQuery;

/** État de la petite fille (State). */
public interface GirlState {

    void update(LittleGirl girl, WorldQuery world, float deltaSeconds);

    boolean canInteract();

    GirlState onInteract(LittleGirl girl, Player player);
}
