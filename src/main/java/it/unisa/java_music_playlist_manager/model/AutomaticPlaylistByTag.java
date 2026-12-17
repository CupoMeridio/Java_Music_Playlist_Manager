package it.unisa.java_music_playlist_manager.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Playlist automatica che raggruppa i brani che possiedono uno specifico {@link Tag}.
 */
public class AutomaticPlaylistByTag extends AutomaticPlaylist {

    private final Tag filterTag;

    @JsonCreator
    public AutomaticPlaylistByTag(
            @JsonProperty("id") String id,
            @JsonProperty("title") String title,
            @JsonProperty("playCount") int playCount,
            @JsonProperty("filterTag") Tag filterTag) {
        super(id, title, playCount);
        this.filterTag = filterTag;
    }

    public AutomaticPlaylistByTag(String title, Tag filterTag) {
        this(null, title, 0, filterTag);
    }

    @Override
    protected boolean matches(Track track) {
        return track.getTags().contains(filterTag);
    }

    public Tag getFilterTag() {
        return filterTag;
    }
}
