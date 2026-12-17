package it.unisa.java_music_playlist_manager.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Playlist automatica che raggruppa i brani di uno specifico genere musicale.
 */
public class AutomaticPlaylistByGenre extends AutomaticPlaylist {

    private final String genreFilter;

    @JsonCreator
    public AutomaticPlaylistByGenre(
            @JsonProperty("id") String id,
            @JsonProperty("title") String title,
            @JsonProperty("playCount") int playCount,
            @JsonProperty("genreFilter") String genreFilter) {
        super(id, title, playCount);
        this.genreFilter = genreFilter;
    }

    public AutomaticPlaylistByGenre(String title, String genreFilter) {
        this(null, title, 0, genreFilter);
    }

    @Override
    protected boolean matches(Track track) {
        return track.getGenre() != null && track.getGenre().equalsIgnoreCase(genreFilter);
    }

    public String getGenreFilter() {
        return genreFilter;
    }
}
