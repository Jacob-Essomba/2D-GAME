package com.twodgame.rules.quest;

import com.twodgame.rules.events.GameEvent;
import com.twodgame.rules.events.ReturnPathEntered;

public final class EscortTheGirl implements QuestStage {

    @Override
    public String objective() {
        return "Ramener la petite fille";
    }

    @Override
    public QuestStage onEvent(GameEvent event) {
        if (event instanceof ReturnPathEntered) {
            return new DefeatTheMonster();
        }
        return this;
    }
}
