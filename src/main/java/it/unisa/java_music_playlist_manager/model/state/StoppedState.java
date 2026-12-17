package it.unisa.java_music_playlist_manager.model.state;

import it.unisa.java_music_playlist_manager.model.PlaybackManager;

/**
 * Lettore fermo: Play avvia la traccia corrente e Next sposta solo l'indice.
 * Gli altri comandi non hanno effetto.
 */
public class StoppedState implements PlaybackState {

    @Override
    public void play(PlaybackManager context) {
        if (context.getCurrentTrack() != null) {
            context.changeState(new PlayingState());
            context.triggerRealPlayback();
        }
    }

    @Override
    public void next(PlaybackManager context) {
        context.advanceTrack();
    }

    @Override
    public void stop(PlaybackManager context) {
        // nessuna riproduzione in corso: il comando non ha effetto
    }

    @Override
    public void nextPlayable(PlaybackManager context) {
        // nessuna riproduzione in corso: il comando non ha effetto
    }

    @Override
    public void previous(PlaybackManager context) {
        // nessuna riproduzione in corso: il comando non ha effetto
    }

    @Override
    public void previousPlayable(PlaybackManager context) {
        // nessuna riproduzione in corso: il comando non ha effetto
    }
}
