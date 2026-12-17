package it.unisa.java_music_playlist_manager.controllers;

import it.unisa.java_music_playlist_manager.model.Library;
import java.util.ArrayDeque;
import java.util.Deque;
import it.unisa.java_music_playlist_manager.HomeController;
import it.unisa.java_music_playlist_manager.model.Playlist;
import it.unisa.java_music_playlist_manager.model.Track;
import it.unisa.java_music_playlist_manager.model.TrackSortOption;
import it.unisa.java_music_playlist_manager.view.QueueViewManager;
import it.unisa.java_music_playlist_manager.view.ViewType;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import org.controlsfx.control.GridView;
import javafx.scene.layout.HBox;
import it.unisa.java_music_playlist_manager.utils.Nodes;
import javafx.scene.Node;

public class ViewNavigationController {

    private ViewType currentViewType = ViewType.MUSIC;
    private Playlist currentOpenedPlaylist = null;

    private final Label viewTitleLabel;
    private final Button actionButton;
    private final Button backButton;
    /** Playlist attraversate per arrivare a quella aperta, la più recente in testa. */
    private final Deque<Playlist> openedContainers = new ArrayDeque<>();
    private final HBox controlsBar;
    private final Button undoButton;
    private final Button playPlaylistButton;
    private final ComboBox<TrackSortOption> sortComboBox;
    private final ToggleButton viewToggleButton;
    private final ToggleButton reorderButton;
    private final TableView<Track> trackTableView;
    private final GridView<Track> trackCardGridView;
    private final TableView<Playlist> playlistTableView;
    private final ListView<QueueViewManager.QueueItem> queueListView;
    private final Node homeView;
    private final HomeController homeViewController;

    private final Runnable showSongsColumns;
    private final Runnable showQueueColumns;
    private final Runnable showPlaylistColumns;
    private final Runnable updatePlayPlaylistButtonState;

    public ViewNavigationController(
            Label viewTitleLabel, Button actionButton, Button backButton, HBox controlsBar,
            Button undoButton, Button playPlaylistButton, ComboBox<TrackSortOption> sortComboBox,
            ToggleButton viewToggleButton, ToggleButton reorderButton,
            TableView<Track> trackTableView, GridView<Track> trackCardGridView,
            TableView<Playlist> playlistTableView, ListView<QueueViewManager.QueueItem> queueListView,
            Node homeView, HomeController homeViewController,
            Runnable showSongsColumns, Runnable showQueueColumns,
            Runnable showPlaylistColumns, Runnable updatePlayPlaylistButtonState) {
        
        this.viewTitleLabel = viewTitleLabel;
        this.actionButton = actionButton;
        this.backButton = backButton;
        this.controlsBar = controlsBar;
        this.undoButton = undoButton;
        this.playPlaylistButton = playPlaylistButton;
        this.sortComboBox = sortComboBox;
        this.viewToggleButton = viewToggleButton;
        this.reorderButton = reorderButton;
        this.trackTableView = trackTableView;
        this.trackCardGridView = trackCardGridView;
        this.playlistTableView = playlistTableView;
        this.queueListView = queueListView;
        this.homeView = homeView;
        this.homeViewController = homeViewController;

        this.showSongsColumns = showSongsColumns;
        this.showQueueColumns = showQueueColumns;
        this.showPlaylistColumns = showPlaylistColumns;
        this.updatePlayPlaylistButtonState = updatePlayPlaylistButtonState;
    }

    public ViewType getCurrentViewType() {
        return currentViewType;
    }

    public Playlist getCurrentOpenedPlaylist() {
        return currentOpenedPlaylist;
    }

    public void handleNavigate(ViewType viewType) {
        if (viewType != null) {
            switch (viewType) {
                case HOME -> handleHomeAction();
                case MUSIC -> handleMusicLibraryAction();
                case QUEUE -> handlePlayQueueAction();
                case PLAYLISTS -> handlePlaylistAction();
                default -> {
                }
            }
        }
    }

    public void handleHomeAction() {
        currentOpenedPlaylist = null;
        enterView(ViewType.HOME, "Home");
        Nodes.setShown(false, actionButton, controlsBar);
        updateContextualUI();
        if (updatePlayPlaylistButtonState != null) {
            updatePlayPlaylistButtonState.run();
        }
        hideReorderButton();
        Nodes.setShown(false, trackTableView, trackCardGridView, playlistTableView, queueListView);
        Nodes.setShown(true, homeView);
        if (homeViewController != null) {
            homeViewController.refreshStats();
        }
    }

    public void handleMusicLibraryAction() {
        hideHomePanel();
        currentOpenedPlaylist = null;
        enterView(ViewType.MUSIC, "Musica");
        showActionButton("Aggiungi brano");
        Nodes.setShown(true, controlsBar);
        updateContextualUI();
        if (showSongsColumns != null) {
            showSongsColumns.run();
        }
    }

    public void handlePlayQueueAction() {
        hideHomePanel();
        currentOpenedPlaylist = null;
        enterView(ViewType.QUEUE, "Coda di riproduzione");
        Nodes.setShown(false, actionButton);
        Nodes.setShown(true, controlsBar);
        updateContextualUI();
        if (showQueueColumns != null) {
            showQueueColumns.run();
        }
    }

    public void handlePlaylistAction() {
        hideHomePanel();
        currentOpenedPlaylist = null;
        enterView(ViewType.PLAYLISTS, "Playlist");
        showActionButton("Nuova playlist");
        Nodes.setShown(true, controlsBar);
        updateContextualUI();
        if (showPlaylistColumns != null) {
            showPlaylistColumns.run();
        }
        if (updatePlayPlaylistButtonState != null) {
            updatePlayPlaylistButtonState.run();
        }
    }

    public void openPlaylistDetail(Playlist playlist) {
        if (currentOpenedPlaylist == null) {
            openedContainers.clear();
        } else {
            openedContainers.push(currentOpenedPlaylist);
        }
        showPlaylistDetail(playlist);
    }

    /** Torna alla playlist da cui si è arrivati, oppure all'elenco delle playlist. */
    public void goBack() {
        while (!openedContainers.isEmpty()) {
            Playlist previous = openedContainers.pop();
            // una playlist nel percorso può essere stata eliminata con un annullamento
            if (Library.getInstance().getPlaylists().contains(previous)) {
                showPlaylistDetail(previous);
                return;
            }
        }
        handlePlaylistAction();
    }

    private void showPlaylistDetail(Playlist playlist) {
        currentOpenedPlaylist = playlist;
        enterView(ViewType.PLAYLIST_DETAIL, playlist.getTitle());
        Nodes.setShown(false, actionButton);
        updateContextualUI();
        if (reorderButton != null) {
            Nodes.setShown(playlist.isManuallyEditable(), reorderButton);
            reorderButton.setSelected(false);
        }
        if (showSongsColumns != null) {
            showSongsColumns.run();
        }
    }

    private void updateContextualUI() {
        boolean isEditableSection = currentViewType == ViewType.MUSIC
                || currentViewType == ViewType.PLAYLISTS
                || currentViewType == ViewType.PLAYLIST_DETAIL;
        boolean isPlaylistListSection = currentViewType == ViewType.PLAYLISTS;
        boolean isTrackSection = currentViewType == ViewType.MUSIC
                || currentViewType == ViewType.PLAYLIST_DETAIL;

        Nodes.setShown(currentViewType == ViewType.PLAYLIST_DETAIL, backButton);
        Nodes.setShown(isEditableSection, undoButton);
        Nodes.setShown(isPlaylistListSection, playPlaylistButton);
        Nodes.setShown(isTrackSection, sortComboBox, viewToggleButton);
    }

    private void hideHomePanel() {
        hideReorderButton();
        Nodes.setShown(false, homeView);
    }

    private void hideReorderButton() {
        if (reorderButton != null) {
            Nodes.setShown(false, reorderButton);
            reorderButton.setSelected(false);
        }
    }

    /** Aggiorna il tipo di vista corrente e il titolo mostrato. */
    private void enterView(ViewType viewType, String title) {
        currentViewType = viewType;
        if (viewTitleLabel != null) {
            viewTitleLabel.setText(title);
        }
    }

    private void showActionButton(String text) {
        if (actionButton != null) {
            actionButton.setText(text);
            Nodes.setShown(true, actionButton);
        }
    }
}
