package it.unisa.java_music_playlist_manager.model.state;

import it.unisa.java_music_playlist_manager.model.PlaybackManager;

/**
 * Riproduzione attiva: Play mette in pausa, i cambi di traccia avviano subito il nuovo brano.
 */
public class PlayingState extends ActiveState {

    @Override
    public void play(PlaybackManager context) {
        context.changeState(new PausedState());
        context.triggerRealPause();
        context.notifyObservers();
    }

    @Override
    protected void onTrackChanged(PlaybackManager context) {
        context.triggerRealPlayback();
    }

    @Override
    protected void onQueueEnd(PlaybackManager context) {
        context.triggerRealStop();
        super.onQueueEnd(context);
    }
}
