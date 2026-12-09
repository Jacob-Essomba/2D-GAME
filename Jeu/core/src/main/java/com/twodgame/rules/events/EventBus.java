package com.twodgame.rules.events;

import java.util.ArrayList;
import java.util.List;

/** Diffuse les événements aux écouteurs (quête, stats…). */
public class EventBus {

    private final List<GameListener> listeners = new ArrayList<>();

    public void subscribe(GameListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void publish(GameEvent event) {
        if (event == null) {
            return;
        }
        for (GameListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}
