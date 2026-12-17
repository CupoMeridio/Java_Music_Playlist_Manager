package it.unisa.java_music_playlist_manager;

import it.unisa.java_music_playlist_manager.model.Library;
import it.unisa.java_music_playlist_manager.model.ManualPlaylist;
import it.unisa.java_music_playlist_manager.model.PlaybackManager;
import it.unisa.java_music_playlist_manager.model.Playlist;
import it.unisa.java_music_playlist_manager.model.Track;
import it.unisa.java_music_playlist_manager.view.ContextMenuManager;
import it.unisa.java_music_playlist_manager.view.ContextMenuManager.ContextMenuActions;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.util.Callback;

/**
 * Factory per le righe della tabella dei brani che implementa il Drag &amp; Drop
 * per il riordinamento.
 */
public class ReorderableTrackRowFactory implements Callback<TableView<Track>, TableRow<Track>> {

    private final BooleanSupplier isReorderMode;
    private final Supplier<Playlist> currentPlaylistProvider;
    private final Runnable onPlaybackChanged;
    private final ContextMenuActions contextMenuActions;

    public ReorderableTrackRowFactory(BooleanSupplier isReorderMode, Supplier<Playlist> currentPlaylistProvider,
            Runnable onPlaybackChanged, ContextMenuActions contextMenuActions) {
        this.isReorderMode = isReorderMode;
        this.currentPlaylistProvider = currentPlaylistProvider;
        this.onPlaybackChanged = onPlaybackChanged;
        this.contextMenuActions = contextMenuActions;
    }

    @Override
    public TableRow<Track> call(TableView<Track> table) {
        TableRow<Track> row = new TableRow<>();
        ContextMenuManager.installTrackMenu(table, row, contextMenuActions);

        row.setOnDragDetected(event -> {
            if (!row.isEmpty() && isReorderMode.getAsBoolean()) {
                Dragboard dragboard = row.startDragAndDrop(TransferMode.MOVE);
                dragboard.setDragView(row.snapshot(null, null));
                ClipboardContent content = new ClipboardContent();
                content.putString(String.valueOf(row.getIndex()));
                dragboard.setContent(content);
                event.consume();
            }
        });

        row.setOnDragOver(event -> {
            if (isReorderDrag(event) && row.getIndex() != draggedIndex(event)) {
                event.acceptTransferModes(TransferMode.MOVE);
                event.consume();
            }
        });

        row.setOnDragEntered(event -> {
            if (isReorderDrag(event) && row.getIndex() != draggedIndex(event)) {
                row.setStyle("-fx-background-color: #dcdcdc;");
            }
        });

        row.setOnDragExited(event -> {
            if (isReorderMode.getAsBoolean()) {
                row.setStyle("");
            }
        });

        row.setOnDragDropped(event -> {
            if (!isReorderDrag(event)) {
                return;
            }
            int from = draggedIndex(event);
            int to = row.isEmpty()
                    ? table.getItems().size()
                    : row.getIndex() + (from < row.getIndex() ? 1 : 0);
            if (from != to) {
                move(from, to);
            }
            event.setDropCompleted(true);
            event.consume();
        });

        return row;
    }

    private boolean isReorderDrag(DragEvent event) {
        return isReorderMode.getAsBoolean() && event.getDragboard().hasString();
    }

    private static int draggedIndex(DragEvent event) {
        return Integer.parseInt(event.getDragboard().getString());
    }

    private void move(int from, int to) {
        if (currentPlaylistProvider.get() instanceof ManualPlaylist playlist) {
            PlaybackManager manager = PlaybackManager.getInstance();
            Track before = manager.getCurrentTrack();

            playlist.moveElement(from, to);
            Library.getInstance().notifyObservers();

            // Se nella posizione corrente c'è ora un altro brano, va riavviata la riproduzione
            Track after = manager.getCurrentTrack();
            if (before != null && after != null && !before.equals(after)) {
                manager.forcePlayCurrent();
                onPlaybackChanged.run();
            }
        }
    }
}
