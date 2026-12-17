package it.unisa.java_music_playlist_manager.view;

import it.unisa.java_music_playlist_manager.model.Playable;
import it.unisa.java_music_playlist_manager.ThemeManager;
import it.unisa.java_music_playlist_manager.model.Library;
import it.unisa.java_music_playlist_manager.model.ManualPlaylist;
import it.unisa.java_music_playlist_manager.model.Playlist;
import it.unisa.java_music_playlist_manager.model.Tag;
import it.unisa.java_music_playlist_manager.model.Track;
import it.unisa.java_music_playlist_manager.model.AddElementToPlaylistCommand;
import it.unisa.java_music_playlist_manager.model.AddPlaylistCommand;
import it.unisa.java_music_playlist_manager.model.command.RenamePlaylistCommand;
import it.unisa.java_music_playlist_manager.model.command.UndoManager;
import it.unisa.java_music_playlist_manager.model.generator.GenrePlaylistGenerator;
import it.unisa.java_music_playlist_manager.model.generator.ManualPlaylistGenerator;
import it.unisa.java_music_playlist_manager.model.generator.PlaylistGenerator;
import it.unisa.java_music_playlist_manager.model.generator.TagPlaylistGenerator;
import it.unisa.java_music_playlist_manager.model.generator.YearPlaylistGenerator;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

/** Dialog per creare, rinominare e popolare le playlist. */
public class PlaylistDialogService {

    public void openCreatePlaylistDialog() {
        askChoice("Nuova playlist", "Scegli il tipo di playlist", "Tipo:",
                List.of("Playlist vuota", "Playlist automatica")).ifPresent(type -> {
                    if ("Playlist vuota".equals(type)) {
                        askText("Nuova playlist", "Crea una nuova playlist", "Nome playlist:", "")
                                .ifPresent(name -> createPlaylist(new ManualPlaylistGenerator(), name));
                    } else {
                        openCreateAutomaticPlaylistDialog();
                    }
                });
    }

    public void openEditPlaylistDialog(Playlist playlist) {
        askText("Modifica playlist", "Modifica il nome della playlist", "Nome playlist:", playlist.getTitle())
                .ifPresent(name -> {
                    try {
                        UndoManager.getInstance().executeCommand(new RenamePlaylistCommand(playlist, name));
                    } catch (IllegalArgumentException e) {
                        showAlert(Alert.AlertType.ERROR, "Errore", "Nome non valido", e.getMessage());
                    }
                });
    }

    public void openAddToPlaylistDialog(Playable element) {
        List<ManualPlaylist> playlists = Library.getInstance().getPlaylists().stream()
                .filter(ManualPlaylist.class::isInstance)
                .map(ManualPlaylist.class::cast)
                .filter(playlist -> playlist.canContain(element))
                .toList();

        if (playlists.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Nessuna playlist", "Non ci sono playlist disponibili",
                    element instanceof Track ? "Crea prima una playlist."
                            : "Serve un'altra playlist manuale che non crei un ciclo.");
            return;
        }

        ChoiceDialog<ManualPlaylist> dialog = new ChoiceDialog<>(playlists.get(0), playlists);
        dialog.setTitle("Aggiungi a playlist");
        dialog.setHeaderText("Scegli la playlist");
        dialog.setContentText("Playlist:");

        ThemeManager.getInstance().showThemedDialog(dialog).ifPresent(playlist ->
                UndoManager.getInstance().executeCommand(new AddElementToPlaylistCommand(playlist, element)));
    }

    private void openCreateAutomaticPlaylistDialog() {
        askChoice("Playlist automatica", "Crea una playlist automatica", "Criterio:",
                List.of("Genere", "Anno", "Tag")).ifPresent(criterion -> {
                    List<Track> tracks = Library.getInstance().getTracks();
                    switch (criterion) {
                        case "Genere" -> createAutomaticPlaylist("genere", "Scegli il genere", "Genere:",
                                tracks.stream().map(Track::getGenre).filter(Objects::nonNull)
                                        .distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList(),
                                "Nessun genere disponibile", "Non ci sono generi disponibili nella libreria.",
                                genre -> "Playlist per " + genre, GenrePlaylistGenerator::new);
                        case "Anno" -> createAutomaticPlaylist("anno", "Scegli l'anno", "Anno:",
                                tracks.stream().map(Track::getYear).filter(Objects::nonNull)
                                        .distinct().sorted().toList(),
                                "Nessun anno disponibile", "Non ci sono anni disponibili nella libreria.",
                                year -> "Playlist del " + year, YearPlaylistGenerator::new);
                        default -> createAutomaticPlaylist("tag", "Scegli il tag", "Tag:",
                                tracks.stream().flatMap(track -> track.getTags().stream()).distinct()
                                        .sorted(Comparator.comparing(Tag::getName, String.CASE_INSENSITIVE_ORDER))
                                        .toList(),
                                "Nessun tag disponibile", "Non ci sono tag associati ai brani nella libreria.",
                                tag -> "Playlist " + tag.getName(), TagPlaylistGenerator::new);
                    }
                });
    }

    /** Fa scegliere il valore del filtro e il nome, poi crea la playlist automatica. */
    private <T> void createAutomaticPlaylist(String criterion, String header, String label, List<T> values,
            String noValuesTitle, String noValuesMessage,
            Function<T, String> defaultName, Function<T, PlaylistGenerator> generator) {
        if (values.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, noValuesTitle, "Playlist automatica non creata",
                    noValuesMessage);
            return;
        }
        askChoice("Playlist automatica per " + criterion, header, label, values).ifPresent(value ->
                askText("Nome playlist", "Inserisci il nome della playlist", "Nome:", defaultName.apply(value))
                        .ifPresent(name -> createPlaylist(generator.apply(value), name)));
    }

    private void createPlaylist(PlaylistGenerator generator, String name) {
        try {
            Playlist playlist = (Playlist) generator.createPlaylist(name);
            UndoManager.getInstance().executeCommand(new AddPlaylistCommand(Library.getInstance(), playlist));
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Errore", "Nome playlist non valido", e.getMessage());
        }
    }

    private <T> Optional<T> askChoice(String title, String header, String label, List<T> options) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(options.get(0), options);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        dialog.setGraphic(null);
        return ThemeManager.getInstance().showThemedDialog(dialog);
    }

    private Optional<String> askText(String title, String header, String label, String initialValue) {
        TextInputDialog dialog = new TextInputDialog(initialValue);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        dialog.setGraphic(null);
        return ThemeManager.getInstance().showThemedDialog(dialog);
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        ThemeManager.getInstance().showThemedDialog(alert);
    }
}
