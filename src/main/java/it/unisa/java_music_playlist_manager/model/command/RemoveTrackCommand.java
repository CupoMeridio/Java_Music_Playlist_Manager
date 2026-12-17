package it.unisa.java_music_playlist_manager.model.command;

import java.util.LinkedHashMap;
import java.util.Map;
import it.unisa.java_music_playlist_manager.model.Library;
import it.unisa.java_music_playlist_manager.model.ManualPlaylist;
import it.unisa.java_music_playlist_manager.model.Playlist;
import it.unisa.java_music_playlist_manager.model.Track;


/**
 * Comando per la rimozione di un brano dalla {@link Library}.
 * Mantiene la memoria delle playlist manuali che contenevano la traccia per consentire
 * il ripristino completo in caso di Undo.
 */
public class RemoveTrackCommand implements Command {
    private final Library library;
    private final Track track;
    /** Contenitori dell'elemento rimosso, con la posizione che vi occupava. */
    private final Map<ManualPlaylist, Integer> affectedPlaylists = new LinkedHashMap<>();

    public RemoveTrackCommand(Library library, Track track) {
        this.library = library;
        this.track = track;
    }

    @Override
    public void execute() {
        // Prima di rimuovere, memorizzo in quali playlist manuali si trovava il brano
        for (Playlist p : library.getPlaylists()) {
            if (p instanceof ManualPlaylist mp && mp.contains(track)) {
                affectedPlaylists.put(mp, mp.indexOf(track));
            }
        }
        library.removeTrack(track);
    }

    public void undo() {
        library.addTrack(track);
        affectedPlaylists.forEach((playlist, position) -> playlist.insert(position, track));
        library.notifyObservers(); // Forza l'aggiornamento grafico generale
    }
}
