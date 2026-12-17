package it.unisa.java_music_playlist_manager.model.generator;

import it.unisa.java_music_playlist_manager.model.AutomaticPlaylist;
import it.unisa.java_music_playlist_manager.model.Track;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Playlist automatica che raggruppa i brani pubblicati in uno specifico anno.
 */
public class AutomaticPlaylistByYear extends AutomaticPlaylist {

    private final int yearFilter;

    @JsonCreator
    public AutomaticPlaylistByYear(
            @JsonProperty("id") String id,
            @JsonProperty("title") String title,
            @JsonProperty("playCount") int playCount,
            @JsonProperty("yearFilter") int yearFilter) {
        super(id, title, playCount);
        this.yearFilter = yearFilter;
    }

    public AutomaticPlaylistByYear(String title, int yearFilter) {
        this(null, title, 0, yearFilter);
    }

    @Override
    protected boolean matches(Track track) {
        return track.getYear() != null && track.getYear() == yearFilter;
    }

    public int getYearFilter() {
        return yearFilter;
    }
}
