package it.unisa.java_music_playlist_manager.model.state;

import it.unisa.java_music_playlist_manager.model.PlaybackManager;

/**
 * Riproduzione sospesa: Play riprende, i cambi di traccia spostano solo gli indici.
 */
public class PausedState extends ActiveState {

    @Override
    public void play(PlaybackManager context) {
        if (context.getCurrentTrack() != null) {
            context.changeState(new PlayingState());
            context.triggerRealPlayback();
        } else {
            // La traccia non è più valida: si torna in Stop
            context.changeState(new StoppedState());
        }
        context.notifyObservers();
    }

    @Override
    protected void onTrackChanged(PlaybackManager context) {
        context.notifyObservers();
    }
}
