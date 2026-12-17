package it.unisa.java_music_playlist_manager.services;

import it.unisa.java_music_playlist_manager.model.Playlist;
import it.unisa.java_music_playlist_manager.model.Tag;
import it.unisa.java_music_playlist_manager.model.Track;

import java.util.List;
import java.util.Locale;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

public class LibrarySearchService {

    public static List<Track> filterTracks(List<Track> tracks, String searchQuery) {
        return filter(tracks, searchQuery, LibrarySearchService::matchesTrackSearch);
    }

    public static List<Playlist> filterPlaylists(List<Playlist> playlists, String searchQuery) {
        return filter(playlists, searchQuery,
                (playlist, query) -> containsSearch(playlist.getTitle(), query));
    }

    private static <T> List<T> filter(List<T> items, String searchQuery, BiPredicate<T, String> matches) {
        if (searchQuery == null || searchQuery.isBlank()) {
            return items;
        }
        String query = searchQuery.trim().toLowerCase(Locale.ROOT);
        return items.stream()
                .filter(item -> matches.test(item, query))
                .collect(Collectors.toList());
    }

    private static boolean matchesTrackSearch(Track track, String query) {
        return containsSearch(track.getTitle(), query)
                || containsSearch(track.getAuthor(), query)
                || containsSearch(track.getAlbum(), query)
                || containsSearch(track.getGenre(), query)
                || containsAnyTag(track, query);
    }

    private static boolean containsAnyTag(Track track, String query) {
        if (track.getTags() == null) {
            return false;
        }

        for (Tag tag : track.getTags()) {
            if (tag != null && containsSearch(tag.getName(), query)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsSearch(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

}
