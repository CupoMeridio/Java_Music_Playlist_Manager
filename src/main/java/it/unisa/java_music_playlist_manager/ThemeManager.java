package it.unisa.java_music_playlist_manager;

import javafx.scene.Scene;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Consumer;

/**
 * ThemeManager gestisce il tema visivo dell'applicazione.
 * 
 * Responsabilità:
 * - Mantiene il catalogo dei temi disponibili.
 * - Applica i CSS del tema selezionato alla scena principale.
 * - Persiste la scelta dell'utente in un file .properties per il riavvio.
 */
public class ThemeManager {

    private static ThemeManager instance;

    /** Fogli di stile di ogni tema, nell'ordine di caricamento. */
    private static final java.util.List<String> STYLESHEETS =
            java.util.List.of("primaryview", "player", "sidebar", "home", "addtrack");

    /** Cartella di salvataggio preferenze (stessa della libreria) */
    private static final String PREFS_PATH = "salvataggio/theme.properties";
    private static final String PREFS_KEY = "activeTheme";

    /** Tema di default */
    private static final String DEFAULT_THEME = "Neo-Pop Brutal";

    /**
     * Catalogo temi: nome → array di percorsi CSS (nell'ordine di caricamento).
     * Ogni tema ha i propri 5 file CSS nella sua sottocartella.
     */
    private final Map<String, String[]> themes = new LinkedHashMap<>();

    /** Tema attualmente attivo */
    private String activeTheme = DEFAULT_THEME;

    /** Scena principale, impostata da App all'avvio */
    private Scene scene;

    /** Listener registrati per essere notificati al cambio del tema */
    private final List<Consumer<String>> themeChangeListeners = new ArrayList<>();

    private ThemeManager() {
        registerThemes();
        loadPreference();
    }

    public static synchronized ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    /** Registra tutti i temi disponibili. */
    private void registerThemes() {
        registerTheme("Neo-Pop Brutal", "neo-pop-brutal");
        registerTheme("Phantom Thief", "phantom-thief");
        registerTheme("Braun Retro-HiFi", "braun-retro-hifi");
        registerTheme("Playful Bento Box", "playful-bento-box");
        registerTheme("Swiss Bauhaus", "swiss-bauhaus");
        registerTheme("Terminal ASCII (Light Mode)", "terminal-ascii-light");
        registerTheme("Terminal ASCII (Dark Mode)", "terminal-ascii-dark");
        registerTheme("Pastel Kawaii", "pastel-kawaii");
        registerTheme("Vaporwave Sunset", "vaporwave-sunset");
    }

    /** Ogni tema ha gli stessi fogli di stile nella propria cartella. */
    private void registerTheme(String name, String folder) {
        themes.put(name, STYLESHEETS.stream()
                .map(sheet -> "/styles/themes/" + folder + "/" + sheet + ".css")
                .toArray(String[]::new));
    }

    /** Restituisce i nomi di tutti i temi disponibili. */
    public java.util.Set<String> getThemeNames() {
        return themes.keySet();
    }

    /** Restituisce il nome del tema attivo. */
    public String getActiveTheme() {
        return activeTheme;
    }

    /** Registra la scena principale. Va chiamato una sola volta da App. */
    public void setScene(Scene scene) {
        this.scene = scene;
    }

    /**
     * Applica il tema selezionato alla scena, sostituendo tutti i CSS precedenti.
     * Salva la scelta nelle preferenze.
     *
     * @param themeName nome del tema (deve esistere nel catalogo)
     */
    public void applyTheme(String themeName) {
        if (!themes.containsKey(themeName)) {
            return;
        }

        activeTheme = themeName;
        applyActiveThemeToScene(scene);
        savePreference();
        notifyThemeChange(activeTheme);
    }

    /** Registra un listener che viene invocato quando cambia il tema attivo. */
    public void addThemeChangeListener(Consumer<String> listener) {
        if (listener != null && !themeChangeListeners.contains(listener)) {
            themeChangeListeners.add(listener);
        }
    }

    /** Rimuove un listener precedentemente registrato. */
    public void removeThemeChangeListener(Consumer<String> listener) {
        themeChangeListeners.remove(listener);
    }

    /** Notifica tutti i listener del cambio di tema. */
    private void notifyThemeChange(String newTheme) {
        for (Consumer<String> listener : new ArrayList<>(themeChangeListeners)) {
            try {
                listener.accept(newTheme);
            } catch (Exception ignored) {
            }
        }
    }

    /** Applica il tema attivo corrente alla scena principale. */
    public void applyActiveTheme() {
        applyActiveThemeToScene(scene);
    }

    /**
     * Applica il tema attivo corrente a una scena secondaria, ad esempio una
     * finestra modale.
     */
    public void applyActiveThemeToScene(Scene targetScene) {
        if (targetScene == null) {
            return;
        }

        targetScene.getStylesheets().clear();
        for (String cssPath : themes.get(activeTheme)) {
            var resource = getClass().getResource(cssPath);
            if (resource != null) {
                targetScene.getStylesheets().add(resource.toExternalForm());
            }
            // Nota: se resource è null il CSS non esiste nel jar → skip silenzioso
            // (non serve else vuoto).
        }
    }

    /**
     * Mostra un Dialog o Alert applicando il tema attivo non appena la scena viene
     * creata.
     * Necessario per garantire l'applicazione dei CSS ai dialoghi JavaFX che
     * istanziano
     * la Scena solo al momento di showAndWait().
     */
    public <T> java.util.Optional<T> showThemedDialog(javafx.scene.control.Dialog<T> dialog) {
        if (dialog != null) {
            dialog.setOnShown(event -> applyActiveThemeToScene(dialog.getDialogPane().getScene()));
            return dialog.showAndWait();
        }
        return java.util.Optional.empty();
    }

    /** Legge la preferenza salvata. */
    private void loadPreference() {
        File file = new File(PREFS_PATH);
        if (!file.exists()) {
            return;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            Properties props = new Properties();
            props.load(fis);
            String saved = props.getProperty(PREFS_KEY);
            if (saved != null && themes.containsKey(saved)) {
                activeTheme = saved;
            }
        } catch (IOException ignored) {
        }
    }

    /** Salva la preferenza su disco. */
    private void savePreference() {
        try {
            File dir = new File("salvataggio");
            // Verifica l'esito: se la cartella non esiste e non può essere creata
            // (es. permessi), la preferenza non può essere salvata.
            if (!dir.exists() && !dir.mkdirs()) {
                return;
            }
            Properties props = new Properties();
            props.setProperty(PREFS_KEY, activeTheme);
            try (FileOutputStream fos = new FileOutputStream(PREFS_PATH)) {
                props.store(fos, "Java Music Playlist Manager - Theme Preference");
            }
        } catch (IOException ignored) {
        }
    }
}
