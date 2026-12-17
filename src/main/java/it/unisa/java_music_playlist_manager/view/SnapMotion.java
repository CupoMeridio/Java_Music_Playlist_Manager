package it.unisa.java_music_playlist_manager.view;

import it.unisa.java_music_playlist_manager.ThemeManager;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * JavaFX CSS non ha una proprietà "transition": i pseudo-stati (:hover,
 * :focused, :pressed) cambiano di scatto, senza interpolazione. Per avere
 * il movimento vero — quello "snap" di Persona 5, non un semplice fade —
 * bisogna animare i parametri via codice, con una Timeline molto corta
 * e un interpolatore che overshoot-a leggermente (l'effetto "elastico").
 */
public final class SnapMotion {

    private static final Duration DURATION = Duration.millis(110);
    // interpolatore "snap": parte veloce, arriva con un piccolo overshoot
    private static final Interpolator SNAP = Interpolator.SPLINE(0.25, 1.0, 0.35, 1.0);

    // Ombra "storta" (dx maggiore di dy): a riposo e allungata in hover/focus
    private static final double REST_DX = 5;
    private static final double REST_DY = 2;
    private static final double HOVER_DX = 10;
    private static final double HOVER_DY = 1;
    /** Spostamento del nodo in hover, verso l'alto a sinistra. */
    private static final double LIFT = -2;

    private SnapMotion() {}

    /**
     * @param baseDx / baseDy   offset dell'ombra a riposo
     * @param hoverDx / hoverDy offset dell'ombra in hover/focus (l'ombra "si allunga")
     * @param liftX / liftY     quanto il nodo si sposta (di solito verso alto-sinistra)
     */
    public static void attach(Region node) {
        DropShadow shadow = new DropShadow(BlurType.THREE_PASS_BOX, Color.BLACK, 0, 1, REST_DX, REST_DY);

        Timeline toHover = timeline(node, shadow, HOVER_DX, HOVER_DY, 1.04, LIFT);
        Timeline toRest = timeline(node, shadow, REST_DX, REST_DY, 1.0, 0);

        // Applica l'ombra di default solo se il tema è Phantom Thief,
        // altrimenti rimuovi l'effetto e resetta le trasformazioni
        Runnable updateEffect = () -> {
            if (isEnabled()) {
                shadow.setOffsetX(REST_DX);
                shadow.setOffsetY(REST_DY);
                node.setEffect(shadow);
            } else {
                toHover.stop();
                toRest.stop();
                node.setEffect(null);
                node.setTranslateX(0);
                node.setTranslateY(0);
                node.setScaleX(1.0);
                node.setScaleY(1.0);
                shadow.setOffsetX(REST_DX);
                shadow.setOffsetY(REST_DY);
            }
        };

        // Applica subito l'effetto iniziale
        updateEffect.run();

        // Registra il listener per aggiornare reattivamente l'effetto al cambio del tema
        ThemeManager.getInstance().addThemeChangeListener(newTheme -> updateEffect.run());

        node.setOnMouseEntered(e -> animate(toRest, toHover));

        node.setOnMouseExited(e -> {
            if (!node.isFocused()) {
                animate(toHover, toRest);
            }
        });

        node.focusedProperty().addListener((obs, was, isNow) -> {
            if (isNow) {
                animate(toRest, toHover);
            } else if (!node.isHover()) {
                animate(toHover, toRest);
            }
        });
    }

    private static boolean isEnabled() {
        return "Phantom Thief".equals(ThemeManager.getInstance().getActiveTheme());
    }

    private static void animate(Timeline from, Timeline to) {
        if (isEnabled()) {
            from.stop();
            to.playFromStart();
        }
    }

    private static Timeline timeline(Region node, DropShadow shadow,
            double dx, double dy, double scale, double lift) {
        return new Timeline(new KeyFrame(DURATION,
                new KeyValue(shadow.offsetXProperty(), dx, SNAP),
                new KeyValue(shadow.offsetYProperty(), dy, SNAP),
                new KeyValue(node.scaleXProperty(), scale, SNAP),
                new KeyValue(node.scaleYProperty(), scale, SNAP),
                new KeyValue(node.translateXProperty(), lift, SNAP),
                new KeyValue(node.translateYProperty(), lift, SNAP)
        ));
    }
}
