
package it.unisa.java_music_playlist_manager.model;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Rappresenta una singola traccia musicale nel dominio dell'applicazione.
 * Contiene i metadati audio (titolo, artista, album, durata, genere, anno, tag, conteggio riproduzioni)
 * ed implementa {@link Playable} per l'inserimento in coda e {@link Subject} per la notifica dei cambiamenti.
 */
public final class Track extends AbstractSubject implements Playable {
        
    private final String id;
    
    private String title;
    
    private String author;
    
    private String album;
    
    private String filePath;
    
    private int duration;
    
    private String genre;
    
    private Integer year;
    
    private Set<Tag> tags;

    private int playCount = 0;

    @JsonCreator
    public Track(
            @JsonProperty("id") String id,
            @JsonProperty("title") String title, 
            @JsonProperty("author") String author, 
            @JsonProperty("album") String album, 
            @JsonProperty("duration") int duration, 
            @JsonProperty("genre") String genre, 
            @JsonProperty("year") Integer year, 
            @JsonProperty("filePath") String filePath,
            @JsonProperty("tags") Set<Tag> tags,
            @JsonProperty("playCount") int playCount) {
        this.id = (id != null) ? id : UUID.randomUUID().toString();
        setTitle(title);
        setAuthor(author);
        setAlbum(album);
        setDuration(duration);
        setGenre(genre);
        setYear(year);
        setFilePath(filePath);
        this.tags = (tags != null) ? tags : new LinkedHashSet<>();
        this.playCount = playCount;
    }
    
    public Track(String title, String author, String album, int duration, String genre, Integer year, String filePath) {
        this(null, title, author, album, duration, genre, year, filePath,
                new LinkedHashSet<>(), 0);
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getAlbum() {
        return album;
    }

    public String getFilePath() {
        return filePath;
    }

    public int getDuration() {
        return duration;
    }

    public String getGenre() {
        return genre;
    }

    public Integer getYear() {
        return year;
    }

    public int getPlayCount() {
        return playCount;
    }

    public String getId() {
        return id;
    }

    public void incrementPlayCount() {
        this.playCount++;
        notifyObservers();
    }

    public void addTag(Tag tag) {
        this.tags.add(tag);
        notifyObservers();
    }
    
    public void removeTag(Tag tag) {
        this.tags.remove(tag);
        notifyObservers();
    }
    
    public void removeAllTags() {
        this.tags.clear();
        notifyObservers();
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Il titolo non può essere vuoto o nullo.");
        }
        if (this.title == null || !this.title.equals(title.trim())) {
            this.title = title.trim();
            notifyObservers();
        }
    }

    public void setAuthor(String author) {
        this.author = trimOrDefault(author, "Sconosciuto");
        notifyObservers();
    }

    public void setAlbum(String album) {
        this.album = trimOrDefault(album, "Sconosciuto");
        notifyObservers();
    }

    public void setDuration(int duration) {
        this.duration = Math.max(0, duration);
        notifyObservers();
    }

    public void setGenre(String genre) {
        this.genre = trimOrDefault(genre, "Generico");
        notifyObservers();
    }

    private static String trimOrDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    public void setYear(Integer year) {
        int thisYear = LocalDate.now().getYear();

        if (year != null) {
            if (year > thisYear) {
                throw new IllegalArgumentException("L'anno non può essere nel futuro.");
            } 
            if (year < 0) {
                year = null;
            }
        }
        this.year = year;

        notifyObservers();
    }

    public void setFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Il percorso del file non può essere vuoto.");
        }
        this.filePath = filePath;
        notifyObservers();
    }
    
    @Override
    @JsonIgnore
    public List<Track> getTracks() {
        return Collections.singletonList(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Track track = (Track) o;
        return Objects.equals(id, track.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
