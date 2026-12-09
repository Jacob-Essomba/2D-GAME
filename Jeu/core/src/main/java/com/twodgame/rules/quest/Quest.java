package com.twodgame.rules.quest;

import com.twodgame.rules.events.GameEvent;
import com.twodgame.rules.events.GameListener;

/**
 * Quête en étapes (State).
 * Elle écoute le bus d'événements : elle ne tient pas la fille par la main.
 */
public class Quest implements GameListener {

    private QuestStage stage = new TalkToShepherdess();

    @Override
    public void onEvent(GameEvent event) {
        stage = stage.onEvent(event);
    }

    public String objective() {
        return stage.objective();
    }

    public boolean allowsHeal() {
        return stage.allowsHeal();
    }

    public boolean isFinished() {
        return stage.isFinished();
    }

    public QuestStage stage() {
        return stage;
    }
}
