package it.unisa.java_music_playlist_manager.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementazione condivisa di {@link Subject}: gestisce la lista degli osservatori
 * per le classi del Model (Library, Track, PlaybackManager).
 */
public abstract class AbstractSubject implements Subject {

    private final List<Observer> observers = new ArrayList<>();

    @Override
    public void attach(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update();
        }
    }
}
