package com.example.myparkingfx.anim;

import javafx.animation.Interpolator;

public final class SineInterpolator extends Interpolator {
    public static final SineInterpolator INSTANCE = new SineInterpolator();
    private SineInterpolator() {}
    @Override protected double curve(double t) {
        return (Math.sin((t * Math.PI) - (Math.PI / 2)) + 1) / 2; // 0..1 weich
    }
}

