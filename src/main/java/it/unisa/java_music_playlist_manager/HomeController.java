package it.unisa.java_music_playlist_manager;

import it.unisa.java_music_playlist_manager.model.Library;
import it.unisa.java_music_playlist_manager.model.Observer;
import it.unisa.java_music_playlist_manager.model.Playable;
import it.unisa.java_music_playlist_manager.model.PlaybackManager;
import it.unisa.java_music_playlist_manager.model.Playlist;
import it.unisa.java_music_playlist_manager.model.Track;
import it.unisa.java_music_playlist_manager.utils.TimeFormatUtils;
import it.unisa.java_music_playlist_manager.view.ContextMenuManager;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

/**
 * HomeController gestisce la schermata principale dell'applicazione.
 * Mostra le statistiche di riproduzione: brani più ascoltati, playlist più popolari
 * e playlist più riprodotte.
 *
 * Si registra come Observer della Library per aggiornarsi automaticamente
 * a ogni modifica del catalogo.
 */
public class HomeController implements Observer {

    @FXML private Label totalTracksLabel;
    @FXML private Label totalPlaylistsLabel;
    @FXML private Label totalPlaysLabel;

    // Brani più riprodotti
    @FXML private TableView<Track> topTracksTable;
    @FXML private TableColumn<Track, Integer> topTrackRankColumn;
    @FXML private TableColumn<Track, String>  topTrackTitleColumn;
    @FXML private TableColumn<Track, String>  topTrackArtistColumn;
    @FXML private TableColumn<Track, Integer> topTrackCountColumn;

    // Playlist con più brani
    @FXML private TableView<Playlist> topPlaylistsTable;
    @FXML private TableColumn<Playlist, Integer> topPlaylistRankColumn;
    @FXML private TableColumn<Playlist, String>  topPlaylistNameColumn;
    @FXML private TableColumn<Playlist, Integer> topPlaylistCountColumn;
    @FXML private TableColumn<Playlist, String>  topPlaylistDurationColumn;

    // Playlist più riprodotte
    @FXML private TableView<Playlist> topPlayedPlaylistsTable;
    @FXML private TableColumn<Playlist, Integer> topPlayedPlaylistRankColumn;
    @FXML private TableColumn<Playlist, String>  topPlayedPlaylistNameColumn;
    @FXML private TableColumn<Playlist, Integer> topPlayedPlaylistPlayCountColumn;
    @FXML private TableColumn<Playlist, Integer> topPlayedPlaylistTrackCountColumn;

    /**
     * Inizializzazione chiamata automaticamente da JavaFX.
     * Configura le colonne delle tabelle, le interazioni utente e carica i dati iniziali.
     */
    @FXML
    public void initialize() {
        setupColumns();
        setupTable(topTracksTable, "Riproduci", "Aggiungi brano alla coda", this::playTrack);
        setupTable(topPlaylistsTable, "Riproduci playlist", "Aggiungi playlist alla coda", this::playPlaylist);
        setupTable(topPlayedPlaylistsTable, "Riproduci playlist", "Aggiungi playlist alla coda", this::playPlaylist);
        Library.getInstance().attach(this);
        PlaybackManager.getInstance().attach(this);
        refreshStats();
    }

    /**
     * Configura le cell-value-factory e le cell-factory delle colonne delle tre tabelle.
     */
    private void setupColumns() {
        rankColumn(topTrackRankColumn);
        column(topTrackTitleColumn, Track::getTitle);
        column(topTrackArtistColumn, Track::getAuthor);
        column(topTrackCountColumn, Track::getPlayCount);

        rankColumn(topPlaylistRankColumn);
        column(topPlaylistNameColumn, Playlist::getTitle);
        column(topPlaylistCountColumn, Playlist::getTrackCount);
        column(topPlaylistDurationColumn, p -> TimeFormatUtils.formatDuration(p.getDuration()));

        rankColumn(topPlayedPlaylistRankColumn);
        column(topPlayedPlaylistNameColumn, Playlist::getTitle);
        column(topPlayedPlaylistPlayCountColumn, Playlist::getPlayCount);
        column(topPlayedPlaylistTrackCountColumn, Playlist::getTrackCount);
    }

    private static <S, T> void column(TableColumn<S, T> column, Function<S, T> value) {
        column.setCellValueFactory(data -> new SimpleObjectProperty<>(value.apply(data.getValue())));
    }

    /** Colonna "#": mostra la posizione della riga in classifica. */
    private static <S> void rankColumn(TableColumn<S, Integer> column) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || getTableRow() == null ? null : String.valueOf(getTableRow().getIndex() + 1));
            }
        });
    }

    /** Doppio click e menu contestuale di una classifica. */
    private <T extends Playable> void setupTable(TableView<T> table, String playLabel, String queueLabel,
            Consumer<T> play) {
        ContextMenuManager.onRowDoubleClick(table, play);
        table.setRowFactory(tv -> {
            TableRow<T> row = new TableRow<>();
            ContextMenuManager.installRowMenu(tv, row, item -> List.of(
                    ContextMenuManager.item(playLabel, () -> play.accept(item)),
                    ContextMenuManager.item(queueLabel, () -> PlaybackManager.getInstance().addToQueue(item))));
            return row;
        });
    }

    /**
     * Aggiorna tutte le statistiche lette dalla Library e dal PlaybackManager.
     * Viene chiamato all'inizializzazione e ogni volta che la Library cambia stato.
     */
    public void refreshStats() {
        List<Track> tracks = Library.getInstance().getTracks();
        List<Playlist> playlists = Library.getInstance().getPlaylists();

        totalTracksLabel.setText(String.valueOf(tracks.size()));
        totalPlaylistsLabel.setText(String.valueOf(playlists.size()));
        totalPlaysLabel.setText(String.valueOf(tracks.stream().mapToInt(Track::getPlayCount).sum()));

        showTop(topTracksTable, tracks, Track::getPlayCount, tracks.isEmpty()
                ? "Non ci sono brani in libreria."
                : "Nessun brano ancora riprodotto. Inizia ad ascoltare!");
        String noPlaylists = "Non ci sono playlist. Creane una dalla sezione Playlist.";
        showTop(topPlaylistsTable, playlists, Playlist::getTrackCount, noPlaylists);
        showTop(topPlayedPlaylistsTable, playlists, Playlist::getPlayCount, noPlaylists);
    }

    /** Mostra i primi 10 elementi in ordine decrescente di punteggio. */
    private <T> void showTop(TableView<T> table, List<T> items, ToIntFunction<T> score, String emptyMessage) {
        table.setItems(FXCollections.observableArrayList(items.stream()
                .sorted(Comparator.comparingInt(score).reversed())
                .limit(10)
                .toList()));
        table.refresh();

        Label placeholder = new Label(emptyMessage);
        placeholder.setStyle("-fx-padding: 20;");
        placeholder.setWrapText(true);
        table.setPlaceholder(placeholder);
    }

    /**
     * Metodo del pattern Observer: aggiorna le statistiche quando la Library notifica un cambiamento.
     */
    @Override
    public void update() {
        Platform.runLater(this::refreshStats);
    }

    /**
     * Avvia la riproduzione del brano selezionato, usando come contesto i brani mostrati in classifica.
     */
    private void playTrack(Track track) {
        PlaybackManager.getInstance().selectAndLoadTrack(track, topTracksTable.getItems());
        PlaybackManager.getInstance().forcePlayCurrent();
    }

    /**
     * Avvia la riproduzione della playlist selezionata se non vuota.
     */
    private void playPlaylist(Playlist playlist) {
        if (!playlist.getTracks().isEmpty()) {
            PlaybackManager.getInstance().play(playlist);
        }
    }
}
