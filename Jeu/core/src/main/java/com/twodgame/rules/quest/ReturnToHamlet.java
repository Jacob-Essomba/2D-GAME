package com.twodgame.rules.quest;

import com.twodgame.rules.events.GameEvent;
import com.twodgame.rules.events.QuestCompleted;

public final class ReturnToHamlet implements QuestStage {

    @Override
    public String objective() {
        return "Parler à la bergère au feu de camp (E)";
    }

    @Override
    public boolean allowsHeal() {
        return true;
    }

    @Override
    public QuestStage onEvent(GameEvent event) {
        if (event instanceof QuestCompleted) {
            return new QuestFinished();
        }
        return this;
    }
}
