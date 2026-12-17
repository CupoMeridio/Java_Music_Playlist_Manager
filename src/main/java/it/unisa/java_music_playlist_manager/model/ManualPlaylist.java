
package it.unisa.java_music_playlist_manager.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

public class ManualPlaylist extends Playlist implements MutablePlaylist {

    private final List<Playable> elements;

    @JsonCreator
    public ManualPlaylist(
            @JsonProperty("id") String id,
            @JsonProperty("title") String title,
            @JsonProperty("playCount") int playCount,
            @JsonProperty("elements") List<Playable> elements) {
        super(id, title, playCount);
        this.elements = (elements != null) ? elements : new ArrayList<>();
    }

    public ManualPlaylist(String title) {
        this(null, title, 0, new ArrayList<>());
    }

    public void add(Playable element) {
        insert(elements.size(), element);
    }

    @Override
    public void insert(int index, Playable element) {
        if (element == null) {
            throw new IllegalArgumentException("Impossibile aggiungere un componente nullo.");
        }
        if (element == this) {
            throw new IllegalArgumentException("Una playlist non può contenere se stessa.");
        }
        if (element instanceof ManualPlaylist playlist && playlist.containsRecursive(this)) {
            throw new IllegalArgumentException("Impossibile creare una dipendenza ciclica tra playlist.");
        }
        elements.add(Math.min(index, elements.size()), element);
    }

    @Override
    public int indexOf(Playable element) {
        return elements.indexOf(element);
    }

    @Override
    public void remove(Playable element) {
        if (element == null) {
            return;
        }
        elements.remove(element);
    }

    @Override
    public void removeTrack(Track track) {
        if (track == null) {
            return;
        }
        elements.remove(track);
    }

    @Override
    public void moveElement(int fromIndex, int toIndex) {
        if (fromIndex < 0 || fromIndex >= elements.size() || toIndex < 0 || toIndex > elements.size()) {
            throw new IndexOutOfBoundsException("Indici di spostamento non validi.");
        }
        if (fromIndex == toIndex) {
            return;
        }
        Playable element = elements.remove(fromIndex);
        if (toIndex > fromIndex) {
            toIndex--;
        }
        elements.add(toIndex, element);
    }

    public boolean contains(Playable element) {
        return elements.contains(element);
    }

    /**
     * Indica se l'elemento può essere inserito: una playlist non può stare in se
     * stessa, comparire due volte nello stesso contenitore o creare un ciclo.
     */
    public boolean canContain(Playable element) {
        if (element == this || (element instanceof Playlist && contains(element))) {
            return false;
        }
        return !(element instanceof ManualPlaylist playlist && playlist.containsRecursive(this));
    }

    /**
     * Sposta il brano alla posizione `from` dell'elenco di {@link #getTracks()}
     * prima di quello in posizione `to`. I brani di una sotto-playlist si
     * spostano insieme a lei.
     */
    public void moveTrack(int from, int to) {
        int source = elementIndexOfTrack(from);
        if (to >= getTracks().size()) {
            moveElement(source, elements.size());
            return;
        }
        int target = elementIndexOfTrack(to > from ? to - 1 : to);
        if (source != target) {
            moveElement(source, source < target ? target + 1 : target);
        }
    }

    /** Posizione dell'elemento che contiene il brano indicato. */
    private int elementIndexOfTrack(int trackIndex) {
        int tracksSoFar = 0;
        for (int i = 0; i < elements.size(); i++) {
            tracksSoFar += elements.get(i).getTracks().size();
            if (trackIndex < tracksSoFar) {
                return i;
            }
        }
        throw new IndexOutOfBoundsException("Posizione del brano non valida: " + trackIndex);
    }

    /** Le playlist contenute direttamente in questa. */
    @JsonIgnore
    public List<Playlist> getSubPlaylists() {
        return elements.stream()
                .filter(Playlist.class::isInstance)
                .map(Playlist.class::cast)
                .toList();
    }

    private boolean containsRecursive(Playable target) {
        for (Playable element : elements) {
            if (element.equals(target)) {
                return true;
            }
            if (element instanceof ManualPlaylist playlist && playlist.containsRecursive(target)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Track> getTracks() {
        List<Track> allTracks = new ArrayList<>();
        for (Playable element : elements) {
            allTracks.addAll(element.getTracks());
        }
        return allTracks;
    }

    @Override
    public void addTrack(Track track) {
        add(track);
    }

    @Override
    public boolean isManuallyEditable() {
        return true;
    }

    public List<Playable> getElements() {
        return elements;
    }
}
