package it.unisa.java_music_playlist_manager.model;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Playlist il cui contenuto è calcolato dinamicamente filtrando i brani della libreria.
 * Le sottoclassi definiscono solo il criterio di selezione.
 */
public abstract class AutomaticPlaylist extends Playlist {

    protected AutomaticPlaylist(String id, String title, int playCount) {
        super(id, title, playCount);
    }

    /** @return true se il brano soddisfa il criterio della playlist. */
    protected abstract boolean matches(Track track);

    @Override
    public List<Track> getTracks() {
        return resolveLibrary().getTracks().stream()
                .filter(this::matches)
                .collect(Collectors.toList());
    }
}
