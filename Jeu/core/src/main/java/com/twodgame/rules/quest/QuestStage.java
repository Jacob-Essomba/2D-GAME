package com.twodgame.rules.quest;

import com.twodgame.rules.events.GameEvent;

/** Une étape de la quête (State). */
public interface QuestStage {

    String objective();

    QuestStage onEvent(GameEvent event);

    default boolean allowsHeal() {
        return false;
    }

    default boolean isFinished() {
        return false;
    }
}
