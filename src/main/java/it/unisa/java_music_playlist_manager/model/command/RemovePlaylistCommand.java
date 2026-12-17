package it.unisa.java_music_playlist_manager.model.command;

import java.util.LinkedHashMap;
import java.util.Map;
import it.unisa.java_music_playlist_manager.model.ManualPlaylist;
import it.unisa.java_music_playlist_manager.model.Library;
import it.unisa.java_music_playlist_manager.model.Playlist;

/**
 * Comando per l'eliminazione di una playlist dalla {@link Library}.
 * Consente di ripristinare la playlist eliminata tramite l'operazione di Undo.
 */
public class RemovePlaylistCommand implements Command {
    private final Library library;
    private final Playlist playlist;
    /** Contenitori dell'elemento rimosso, con la posizione che vi occupava. */
    private final Map<ManualPlaylist, Integer> containers = new LinkedHashMap<>();

    public RemovePlaylistCommand(Library library, Playlist playlist) {
        this.library = library;
        this.playlist = playlist;
    }

    public void execute() {
        containers.clear();
        for (Playlist other : library.getPlaylists()) {
            if (other instanceof ManualPlaylist container && container.contains(playlist)) {
                containers.put(container, container.indexOf(playlist));
            }
        }
        library.removePlaylist(playlist);
    }

    public void undo() {
        library.addPlaylist(playlist);
        containers.forEach((container, position) -> container.insert(position, playlist));
        library.notifyObservers();
    }
}
