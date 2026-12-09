package com.twodgame.rules.quest;

import com.twodgame.rules.events.GameEvent;
import com.twodgame.rules.events.GirlFound;

public final class FindTheGirl implements QuestStage {

    @Override
    public String objective() {
        return "Retrouver la petite fille (E)";
    }

    @Override
    public QuestStage onEvent(GameEvent event) {
        if (event instanceof GirlFound) {
            return new EscortTheGirl();
        }
        return this;
    }
}
