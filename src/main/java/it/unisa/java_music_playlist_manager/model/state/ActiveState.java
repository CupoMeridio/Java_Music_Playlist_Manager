package it.unisa.java_music_playlist_manager.model.state;

import it.unisa.java_music_playlist_manager.model.PlaybackManager;

/**
 * Comportamento comune agli stati con una riproduzione in corso o sospesa.
 * Play dipende dallo stato concreto; Stop e la navigazione sono condivisi.
 */
abstract class ActiveState implements PlaybackState {

    /** Chiamato dopo uno spostamento che ha selezionato una traccia valida. */
    protected abstract void onTrackChanged(PlaybackManager context);

    /** Chiamato quando avanzando si supera la fine della coda. */
    protected void onQueueEnd(PlaybackManager context) {
        context.resetQueue();
        context.changeState(new StoppedState());
        context.notifyObservers();
    }

    @Override
    public void stop(PlaybackManager context) {
        context.triggerRealStop();
        context.resetQueue();
        context.changeState(new StoppedState());
        context.notifyObservers();
    }

    @Override
    public void next(PlaybackManager context) {
        context.advanceTrack();
        afterAdvance(context);
    }

    @Override
    public void nextPlayable(PlaybackManager context) {
        context.advancePlayable();
        afterAdvance(context);
    }

    @Override
    public void previous(PlaybackManager context) {
        context.regressTrack();
        afterRegress(context);
    }

    @Override
    public void previousPlayable(PlaybackManager context) {
        context.regressPlayable();
        afterRegress(context);
    }

    private void afterAdvance(PlaybackManager context) {
        if (context.getCurrentTrack() != null) {
            onTrackChanged(context);
        } else {
            onQueueEnd(context);
        }
    }

    private void afterRegress(PlaybackManager context) {
        if (context.getCurrentTrack() != null) {
            onTrackChanged(context);
        }
    }
}
