package it.unisa.java_music_playlist_manager.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.java_music_playlist_manager.dao.JsonLibraryDAO;
import it.unisa.java_music_playlist_manager.model.command.Command;
import it.unisa.java_music_playlist_manager.model.command.RemoveElementFromPlaylistCommand;
import it.unisa.java_music_playlist_manager.model.command.RemovePlaylistCommand;
import it.unisa.java_music_playlist_manager.model.command.RemoveTrackCommand;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Playlist dentro playlist (Composite). */
class NestedPlaylistTest {

    private final Library library = Library.getInstance();
    private final Track a = track("A");
    private final Track b = track("B");
    private final Track c = track("C");
    private final Track d = track("D");
    private ManualPlaylist parent;
    private ManualPlaylist child;

    private static Track track(String title) {
        return new Track(title, "Autore", "Album", 100, "Rock", 2000, title + ".mp3");
    }

    @BeforeEach
    void setUp() {
        clearLibrary();
        List.of(a, b, c, d).forEach(library::addTrack);
        child = new ManualPlaylist("Figlia");
        child.add(b);
        child.add(c);
        parent = new ManualPlaylist("Contenitore");
        parent.add(a);
        parent.add(child);
        parent.add(d);
        library.addPlaylist(child);
        library.addPlaylist(parent);
    }

    @AfterEach
    void clearLibrary() {
        library.getPlaylists().forEach(library::removePlaylist);
        library.getTracks().forEach(library::removeTrack);
    }

    @Test
    void rejectsItselfDuplicatesAndCycles() {
        assertFalse(parent.canContain(parent));
        assertFalse(parent.canContain(child));
        assertFalse(child.canContain(parent));
        assertTrue(parent.canContain(a));
        assertTrue(parent.canContain(new ManualPlaylist("Altra")));
    }

    @Test
    void movingATrackOfASubPlaylistMovesTheWholeSubPlaylist() {
        parent.moveTrack(1, 0);
        assertEquals(List.of(b, c, a, d), parent.getTracks());
        parent.moveTrack(0, 4);
        assertEquals(List.of(a, d, b, c), parent.getTracks());
    }

    @Test
    void droppingOntoASubPlaylistJumpsOverIt() {
        parent.moveTrack(0, 2);
        assertEquals(List.of(b, c, a, d), parent.getTracks());
        parent.moveTrack(3, 0);
        assertEquals(List.of(d, b, c, a), parent.getTracks());
    }

    @Test
    void movingInsideTheSameSubPlaylistChangesNothing() {
        parent.moveTrack(2, 1);
        assertEquals(List.of(a, b, c, d), parent.getTracks());
    }

    @Test
    void deletingASubPlaylistIsUndoneInItsContainersToo() {
        RemovePlaylistCommand command = new RemovePlaylistCommand(library, child);
        command.execute();
        assertEquals(List.of(a, d), parent.getTracks());
        command.undo();
        assertEquals(List.of(a, child, d), parent.getElements());
    }

    @Test
    void undoingARemovalRestoresThePosition() {
        Command command = new RemoveElementFromPlaylistCommand(parent, child);
        command.execute();
        command.undo();
        assertEquals(List.of(a, child, d), parent.getElements());
    }

    @Test
    void undoingATrackDeletionRestoresThePosition() {
        Command command = new RemoveTrackCommand(library, a);
        command.execute();
        command.undo();
        assertEquals(List.of(a, child, d), parent.getElements());
    }

    @Test
    void reloadedSubPlaylistIsTheLibraryInstance(@TempDir Path directory) throws IOException {
        JsonLibraryDAO dao = new JsonLibraryDAO(directory.resolve("library.json").toString());
        dao.save(library);
        dao.load();
        List<Playlist> playlists = library.getPlaylists();
        ManualPlaylist reloadedParent = (ManualPlaylist) playlists.get(1);
        assertSame(playlists.get(0), reloadedParent.getSubPlaylists().get(0));
        assertSame(library.getTracks().get(0), reloadedParent.getElements().get(0));
    }
}
