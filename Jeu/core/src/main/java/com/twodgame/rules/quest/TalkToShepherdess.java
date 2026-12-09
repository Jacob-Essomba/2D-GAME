package com.twodgame.rules.quest;

import com.twodgame.rules.events.GameEvent;
import com.twodgame.rules.events.ShepherdessTalked;

public final class TalkToShepherdess implements QuestStage {

    @Override
    public String objective() {
        return "Parler à la bergère (E)";
    }

    @Override
    public QuestStage onEvent(GameEvent event) {
        if (event instanceof ShepherdessTalked) {
            return new TakeTheSword();
        }
        return this;
    }
}
