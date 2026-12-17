package it.unisa.java_music_playlist_manager.view;

import it.unisa.java_music_playlist_manager.TagCellFactory;
import it.unisa.java_music_playlist_manager.model.Playlist;
import it.unisa.java_music_playlist_manager.model.Tag;
import it.unisa.java_music_playlist_manager.model.Track;
import it.unisa.java_music_playlist_manager.utils.TimeFormatUtils;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
/**
 * Factory per la creazione e configurazione delle colonne delle tabelle.
 * Centralizza la definizione grafica e il binding dei dati.
 */
public class TableColumnFactory {

    public static List<TableColumn<Track, ?>> createTrackColumns(Consumer<Track> onPlayAction) {
        TableColumn<Track, Void> playCol = new TableColumn<>("");
        playCol.setMinWidth(40);
        playCol.setPrefWidth(44);
        playCol.setMaxWidth(48);
        playCol.setResizable(false);
        playCol.setSortable(false);
        playCol.setCellFactory(col -> new TableCell<>() {
            private final Button playBtn = new Button();
            {
                playBtn.getStyleClass().add("table-play-button");
                playBtn.setMinSize(22, 22);
                playBtn.setPrefSize(22, 22);
                playBtn.setMaxSize(22, 22);
                FontIcon playIcon = new FontIcon("fas-play");
                playIcon.getStyleClass().add("table-play-icon");
                playIcon.setMouseTransparent(true);
                playBtn.setGraphic(playIcon);
                playBtn.setOnAction(event -> {
                    event.consume();
                    Track track = getTableRow() != null ? getTableRow().getItem() : null;
                    if (track != null && onPlayAction != null) {
                        onPlayAction.accept(track);
                    }
                });
                playBtn.setOnMouseClicked(javafx.scene.input.MouseEvent::consume);
                setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    setGraphic(playBtn);
                }
            }
        });

        TableColumn<Track, String> titleCol = createColumn("Titolo", 160, 220, Track::getTitle);
        TableColumn<Track, String> artistCol = createColumn("Artista", 120, 160, Track::getAuthor);
        TableColumn<Track, String> albumCol = createColumn("Album", 120, 160, Track::getAlbum);

        TableColumn<Track, String> yearCol = createColumn("Anno", 60, 70,
                track -> track.getYear() == null ? "" : String.valueOf(track.getYear()));
        yearCol.setMaxWidth(80);

        TableColumn<Track, String> genreCol = createColumn("Genere", 90, 110, Track::getGenre);

        TableColumn<Track, String> durationCol = createColumn("Durata", 65, 75,
                track -> TimeFormatUtils.formatDuration(track.getDuration()));
        durationCol.setMaxWidth(85);

        TableColumn<Track, Set<Tag>> tagCol = new TableColumn<>("Tag");
        tagCol.setMinWidth(120);
        tagCol.setPrefWidth(160);
        tagCol.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getTags()));
        tagCol.setCellFactory(new TagCellFactory());

        return Arrays.asList(playCol, titleCol, artistCol, albumCol, yearCol, genreCol, durationCol, tagCol);
    }

    public static List<TableColumn<Playlist, ?>> createPlaylistColumns() {
        TableColumn<Playlist, String> nameCol = createColumn("Nome Playlist", 200, 350, Playlist::getTitle);

        TableColumn<Playlist, Integer> countCol = new TableColumn<>("Numero Brani");
        countCol.setMinWidth(90);
        countCol.setPrefWidth(110);
        countCol.setMaxWidth(130);
        countCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getTrackCount()).asObject());

        TableColumn<Playlist, String> durationCol = createColumn("Durata Totale", 85, 100,
                playlist -> TimeFormatUtils.formatDuration(playlist.getDuration()));
        durationCol.setMaxWidth(120);

        return Arrays.asList(nameCol, countCol, durationCol);
    }

    private static <S> TableColumn<S, String> createColumn(String title, double minWidth, double prefWidth,
            Function<S, String> mapper) {
        TableColumn<S, String> col = new TableColumn<>(title);
        col.setMinWidth(minWidth);
        col.setPrefWidth(prefWidth);
        col.setCellValueFactory(data -> new SimpleStringProperty(mapper.apply(data.getValue())));
        return col;
    }
}
