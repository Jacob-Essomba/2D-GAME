package com.twodgame.rules.quest;

import com.twodgame.rules.events.GameEvent;

public final class QuestFinished implements QuestStage {

    @Override
    public String objective() {
        return "Fin";
    }

    @Override
    public boolean allowsHeal() {
        return true;
    }

    @Override
    public boolean isFinished() {
        return true;
    }

    @Override
    public QuestStage onEvent(GameEvent event) {
        return this;
    }
}
