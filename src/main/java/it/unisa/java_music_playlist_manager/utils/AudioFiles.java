package it.unisa.java_music_playlist_manager.utils;

import java.io.File;
import java.util.List;
import java.util.Locale;
import javafx.stage.FileChooser;

/** Formati audio supportati e cartella proposta nei selettori di file. */
public final class AudioFiles {

    private static final List<String> EXTENSIONS = List.of(".mp3", ".wav", ".m4a");

    private AudioFiles() {
    }

    public static boolean isSupported(File file) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        return EXTENSIONS.stream().anyMatch(name::endsWith);
    }

    /** La cartella "Music"/"Musica" dell'utente, o la home se non esistono. */
    public static File musicDirectory() {
        File home = new File(System.getProperty("user.home"));
        for (String name : new String[] {"Music", "Musica"}) {
            File directory = new File(home, name);
            if (directory.isDirectory()) {
                return directory;
            }
        }
        return home;
    }

    public static FileChooser newFileChooser() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleziona File Audio");
        chooser.setInitialDirectory(musicDirectory());
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File Audio",
                EXTENSIONS.stream().map(extension -> "*" + extension).toList()));
        return chooser;
    }
}
