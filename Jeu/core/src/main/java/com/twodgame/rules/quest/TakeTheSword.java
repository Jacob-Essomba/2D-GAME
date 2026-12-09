package com.twodgame.rules.quest;

import com.twodgame.rules.events.GameEvent;
import com.twodgame.rules.events.SwordPickedUp;

public final class TakeTheSword implements QuestStage {

    @Override
    public String objective() {
        return "Prendre l'épée";
    }

    @Override
    public QuestStage onEvent(GameEvent event) {
        if (event instanceof SwordPickedUp) {
            return new FindTheGirl();
        }
        return this;
    }
}
