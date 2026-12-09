package com.twodgame.rules.quest;

import com.twodgame.rules.events.BeastDefeated;
import com.twodgame.rules.events.GameEvent;
import com.twodgame.rules.events.GameListener;
import com.twodgame.rules.events.MonsterDefeated;

/** Stats de fin : temps et bêtes. Écoute le bus, les bêtes ne connaissent pas le HUD. */
public class RunStats implements GameListener {

    private float timeSeconds;
    private int beastsDefeated;
    private boolean running = true;

    public void update(float deltaSeconds) {
        if (running) {
            timeSeconds += deltaSeconds;
        }
    }

    public void stop() {
        running = false;
    }

    @Override
    public void onEvent(GameEvent event) {
        if (event instanceof BeastDefeated || event instanceof MonsterDefeated) {
            beastsDefeated++;
        }
    }

    public float getTimeSeconds() {
        return timeSeconds;
    }

    public int getBeastsDefeated() {
        return beastsDefeated;
    }

    public String summary() {
        int seconds = (int) timeSeconds;
        return "Temps " + seconds + "s  |  Bêtes " + beastsDefeated;
    }
}
