package it.unisa.java_music_playlist_manager.view;

import it.unisa.java_music_playlist_manager.model.Playable;
import it.unisa.java_music_playlist_manager.model.ManualPlaylist;
import it.unisa.java_music_playlist_manager.model.Playlist;
import it.unisa.java_music_playlist_manager.model.Track;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.beans.binding.Bindings;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/** Interazioni con le righe delle tabelle: menu contestuali e doppio click. */
public final class ContextMenuManager {

    public interface ContextMenuActions {
        void onEditTrack(Track track);

        void onDeleteTrack(Track track);

        void onAddToPlaylist(Playable element);

        void onAddTrackToQueue(Track track);

        void onEditPlaylist(Playlist playlist);

        void onDeletePlaylist(Playlist playlist);

        void onAddPlaylistToQueue(Playlist playlist);

        void onRemoveFromPlaylist(Playable element, Playlist playlist);

        Playlist getCurrentOpenedPlaylist();
    }

    private ContextMenuManager() {
    }

    public static MenuItem item(String label, Runnable action) {
        MenuItem item = new MenuItem(label);
        item.setOnAction(event -> action.run());
        return item;
    }

    /**
     * Associa a una riga non vuota un menu contestuale le cui voci vengono create
     * ad ogni apertura per l'elemento mostrato; il tasto destro seleziona la riga.
     */
    public static <T> void installRowMenu(TableView<T> table, TableRow<T> row,
            Function<T, List<MenuItem>> items) {
        row.setOnMousePressed(event -> {
            if (!row.isEmpty() && event.getButton() == MouseButton.SECONDARY) {
                table.getSelectionModel().select(row.getItem());
            }
        });
        // La voce fittizia serve perché JavaFX non mostra (né notifica) un menu vuoto
        ContextMenu menu = new ContextMenu(new MenuItem());
        menu.setOnShowing(event -> menu.getItems().setAll(items.apply(row.getItem())));
        row.contextMenuProperty().bind(
                Bindings.when(row.emptyProperty()).then((ContextMenu) null).otherwise(menu));
    }

    public static void installTrackMenu(TableView<Track> table, TableRow<Track> row, ContextMenuActions actions) {
        installRowMenu(table, row, track -> {
            List<MenuItem> items = new ArrayList<>(List.of(
                    item("Modifica brano", () -> actions.onEditTrack(track)),
                    item("Elimina brano", () -> actions.onDeleteTrack(track)),
                    item("Aggiungi a playlist", () -> actions.onAddToPlaylist(track)),
                    item("Aggiungi brano alla coda", () -> actions.onAddTrackToQueue(track))));
            Playlist opened = actions.getCurrentOpenedPlaylist();
            // i brani delle sotto-playlist si rimuovono da lì, non dal contenitore
            if (opened instanceof ManualPlaylist manual && manual.contains(track)) {
                items.add(item("Rimuovi dalla playlist", () -> actions.onRemoveFromPlaylist(track, opened)));
            }
            return items;
        });
    }

    public static void setupPlaylistContextMenu(TableView<Playlist> table, ContextMenuActions actions) {
        if (table == null) {
            return;
        }
        table.setRowFactory(tv -> {
            TableRow<Playlist> row = new TableRow<>();
            installRowMenu(tv, row, playlist -> List.of(
                    item("Modifica playlist", () -> actions.onEditPlaylist(playlist)),
                    item("Elimina playlist", () -> actions.onDeletePlaylist(playlist)),
                    item("Aggiungi a playlist", () -> actions.onAddToPlaylist(playlist)),
                    item("Aggiungi playlist alla coda", () -> actions.onAddPlaylistToQueue(playlist))));
            return row;
        });
    }

    /**
     * Esegue l'azione al doppio click sulla riga selezionata, ignorando i click
     * su aree vuote o sull'intestazione.
     */
    /** Menu delle sotto-playlist mostrate nel dettaglio di una playlist. */
    public static void setupSubPlaylistContextMenu(TableView<Playlist> table, ContextMenuActions actions) {
        table.setRowFactory(tv -> {
            TableRow<Playlist> row = new TableRow<>();
            installRowMenu(tv, row, playlist -> List.of(
                    item("Aggiungi playlist alla coda", () -> actions.onAddPlaylistToQueue(playlist)),
                    item("Rimuovi dalla playlist",
                            () -> actions.onRemoveFromPlaylist(playlist, actions.getCurrentOpenedPlaylist()))));
            return row;
        });
    }

    public static <T> void onRowDoubleClick(TableView<T> table, Consumer<T> action) {
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && event.getButton() == MouseButton.PRIMARY) {
                T selected = table.getSelectionModel().getSelectedItem();
                if (selected != null && isOnRow(event, selected)) {
                    action.accept(selected);
                }
            }
        });
    }

    private static boolean isOnRow(MouseEvent event, Object item) {
        Node node = event.getPickResult().getIntersectedNode();
        while (node != null) {
            if (node instanceof TableRow<?> row) {
                return Objects.equals(row.getItem(), item);
            }
            node = node.getParent();
        }
        return false;
    }
}
