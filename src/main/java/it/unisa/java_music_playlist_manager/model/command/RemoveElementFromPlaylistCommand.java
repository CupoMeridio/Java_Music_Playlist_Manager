package it.unisa.java_music_playlist_manager.model.command;

import it.unisa.java_music_playlist_manager.model.Library;
import it.unisa.java_music_playlist_manager.model.MutablePlaylist;
import it.unisa.java_music_playlist_manager.model.Playable;

/**
 * Comando per la rimozione di un elemento {@link Playable} da una {@link MutablePlaylist}.
 * Consente di ripristinare l'elemento rimosso in caso di Undo.
 */
public class RemoveElementFromPlaylistCommand implements Command {
    private final MutablePlaylist playlist;
    private final Playable element;
    private int position;

    public RemoveElementFromPlaylistCommand(MutablePlaylist playlist, Playable element) {
        this.playlist = playlist;
        this.element = element;
    }

    @Override
    public void execute() {
        position = playlist.indexOf(element);
        playlist.remove(element);
        Library.getInstance().notifyObservers();
    }

    @Override
    public void undo() {
        playlist.insert(position, element);
        Library.getInstance().notifyObservers();
    }
}
