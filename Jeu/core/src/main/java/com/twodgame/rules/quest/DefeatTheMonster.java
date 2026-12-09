package com.twodgame.rules.quest;

import com.twodgame.rules.events.GameEvent;
import com.twodgame.rules.events.MonsterDefeated;

public final class DefeatTheMonster implements QuestStage {

    @Override
    public String objective() {
        return "Vaincre le monstre de la forêt";
    }

    @Override
    public QuestStage onEvent(GameEvent event) {
        if (event instanceof MonsterDefeated) {
            return new ReturnToHamlet();
        }
        return this;
    }
}
