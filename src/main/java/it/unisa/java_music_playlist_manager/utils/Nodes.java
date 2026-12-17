package it.unisa.java_music_playlist_manager.utils;

import javafx.scene.Node;

/** Piccole operazioni ricorrenti sui nodi JavaFX. */
public final class Nodes {

    private Nodes() {
    }

    /** Mostra o nasconde i nodi (ignorando i null), escludendoli anche dal layout. */
    public static void setShown(boolean shown, Node... nodes) {
        for (Node node : nodes) {
            if (node != null) {
                node.setVisible(shown);
                node.setManaged(shown);
            }
        }
    }
}
