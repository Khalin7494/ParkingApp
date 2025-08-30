package com.example.myparkingfx.anim;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Node;
import javafx.scene.effect.ColorAdjust;
import javafx.util.Duration;

public final class BrightnessPulse {
    private BrightnessPulse() {}

    /** Fügt einer Node einen ColorAdjust hinzu und startet eine Sinus-Puls-Animation. */
    public static Timeline attach(Node target, double amplitude, double periodSeconds) {
        ColorAdjust ca = new ColorAdjust();
        target.setEffect(ca);

        DoubleProperty b = new SimpleDoubleProperty(0);
        ca.brightnessProperty().bind(b);

        Timeline tl = new Timeline(
                new KeyFrame(Duration.seconds(0),           new KeyValue(b, -amplitude, SineInterpolator.INSTANCE)),
                new KeyFrame(Duration.seconds(periodSeconds/2.0), new KeyValue(b,  amplitude, SineInterpolator.INSTANCE)),
                new KeyFrame(Duration.seconds(periodSeconds),     new KeyValue(b, -amplitude, SineInterpolator.INSTANCE))
        );
        tl.setCycleCount(Timeline.INDEFINITE);
        tl.play();
        return tl;
    }
}
