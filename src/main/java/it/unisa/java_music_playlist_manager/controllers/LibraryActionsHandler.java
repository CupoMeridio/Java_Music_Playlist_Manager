package it.unisa.java_music_playlist_manager.controllers;

import it.unisa.java_music_playlist_manager.ThemeManager;
import it.unisa.java_music_playlist_manager.model.Library;
import it.unisa.java_music_playlist_manager.model.ManualPlaylist;
import it.unisa.java_music_playlist_manager.model.PlaybackManager;
import it.unisa.java_music_playlist_manager.model.Playlist;
import it.unisa.java_music_playlist_manager.model.Track;
import it.unisa.java_music_playlist_manager.model.command.Command;
import it.unisa.java_music_playlist_manager.model.command.RemoveElementFromPlaylistCommand;
import it.unisa.java_music_playlist_manager.model.command.RemovePlaylistCommand;
import it.unisa.java_music_playlist_manager.model.command.RemoveTrackCommand;
import it.unisa.java_music_playlist_manager.model.command.UndoManager;
import it.unisa.java_music_playlist_manager.view.ContextMenuManager;
import it.unisa.java_music_playlist_manager.view.PlaylistDialogService;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class LibraryActionsHandler implements ContextMenuManager.ContextMenuActions {

    private final PlaylistDialogService dialogService;
    private final Supplier<Playlist> currentOpenedPlaylistSupplier;
    private final Consumer<Track> openEditTrackViewAction;

    public LibraryActionsHandler(
            PlaylistDialogService dialogService,
            Supplier<Playlist> currentOpenedPlaylistSupplier,
            Consumer<Track> openEditTrackViewAction) {
        this.dialogService = dialogService;
        this.currentOpenedPlaylistSupplier = currentOpenedPlaylistSupplier;
        this.openEditTrackViewAction = openEditTrackViewAction;
    }

    @Override
    public void onEditTrack(Track track) {
        if (track != null) {
            openEditTrackViewAction.accept(track);
        }
    }

    @Override
    public void onDeleteTrack(Track selectedTrack) {
        if (selectedTrack == null) {
            return;
        }
        if (confirmDeletion("Eliminare il brano selezionato?", "Stai per eliminare \"" + selectedTrack.getTitle()
                + "\" dalla libreria.\nVerrà rimosso anche da tutte le playlist.")) {
            Command removeCmd = new RemoveTrackCommand(Library.getInstance(), selectedTrack);
            UndoManager.getInstance().executeCommand(removeCmd);
        }
    }

    @Override
    public void onAddTrackToPlaylist(Track selectedTrack) {
        if (selectedTrack == null) {
            return;
        }
        dialogService.openAddTrackToPlaylistDialog(selectedTrack);
    }

    @Override
    public void onAddTrackToQueue(Track track) {
        if (track != null) {
            PlaybackManager.getInstance().addToQueue(track);
        }
    }

    @Override
    public void onEditPlaylist(Playlist selectedPlaylist) {
        if (selectedPlaylist == null) {
            return;
        }
        dialogService.openEditPlaylistDialog(selectedPlaylist);
    }

    @Override
    public void onDeletePlaylist(Playlist selectedPlaylist) {
        if (selectedPlaylist == null) {
            return;
        }
        if (confirmDeletion("Eliminare la playlist selezionata?",
                "I brani resteranno disponibili nella libreria musicale.")) {
            Command deletePlaylistCmd = new RemovePlaylistCommand(Library.getInstance(), selectedPlaylist);
            UndoManager.getInstance().executeCommand(deletePlaylistCmd);
        }
    }

    @Override
    public void onAddPlaylistToQueue(Playlist playlist) {
        if (playlist != null) {
            PlaybackManager.getInstance().addToQueue(playlist);
        }
    }

    @Override
    public void onRemoveFromPlaylist(Track selectedTrack, Playlist currentOpenedPlaylist) {
        if (selectedTrack != null && currentOpenedPlaylist instanceof ManualPlaylist manualPlaylist) {
            Command removeCmd = new RemoveElementFromPlaylistCommand(manualPlaylist, selectedTrack);
            UndoManager.getInstance().executeCommand(removeCmd);
        }
    }

    @Override
    public Playlist getCurrentOpenedPlaylist() {
        return currentOpenedPlaylistSupplier.get();
    }

    private static boolean confirmDeletion(String header, String content) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Conferma eliminazione");
        confirmAlert.setHeaderText(header);
        confirmAlert.setContentText(content);
        return ThemeManager.getInstance().showThemedDialog(confirmAlert).filter(r -> r == ButtonType.OK).isPresent();
    }
}
