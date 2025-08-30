package com.example.myparkingfx.anim;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.util.Duration;

import java.util.IdentityHashMap;
import java.util.Map;

public final class NeonBorderAnimator {

    public static final class Params {
        // Farbbereich: Türkis/Hellblau -> Violett -> Pink (185-325)
        public double hueStart = 85;
        public double hueEnd   = 325;
        // "Lämpchen"-Dichte (1 = sehr deutlich)
        public int stopCount = 3;
        // Bewegungsgeschwindigkeit der Animation (Ping-Pong)
        public double speedCyclesPerSecond = 0.60;
        // Sättigung/Helligkeit
        public double saturation = 0.95;
        public double minBrightness = 0.72;
        public double maxBrightness = 2.00;
        // Rahmen
        public double borderWidth = 2.0;
        public CornerRadii radii = new CornerRadii(4);
        public DropShadow glow = null;

        // --- NEU: Optionaler spatialer Color-Shift (entlang der Rahmenlänge) ---
        /** Aktiviert einen zusätzlichen Farbverlauf entlang des Rahmens. */
        public boolean enableSpatialHueGradient = true;

        /**
         * Wie stark darf der räumliche Farbanteil ausschlagen?
         * 0.0 = kein räumlicher Hue-Anteil, 1.0 = bis zur vollen Hue-Range.
         * Wird immer auf [hueStart..hueEnd] geclamped.
         */
        public double spatialHueFractionOfRange = 0.60;

        /** Wie weit dürfen die "Lämpchen" positionsmäßig wandern (0..1). */
        public double travelAmount = 0.80;
    }

    public static final class Handle {
        private final Region region;
        private final Params p;
        private final Timeline timeline;

        private final DoubleProperty phase = new SimpleDoubleProperty(0.0); // 0..1
        private double direction = +1.0;

        private Handle(Region region, Params p) {
            this.region = region;
            this.p = p;

            applyBorder(phase.get());
            if (p.glow != null) region.setEffect(p.glow);

            this.timeline = new Timeline(new KeyFrame(Duration.millis(16.67), e -> tick(0.01667)));
            this.timeline.setCycleCount(Timeline.INDEFINITE);
            this.timeline.play();
        }

        private void tick(double dtSeconds) {
            double step = p.speedCyclesPerSecond * dtSeconds;
            double next = phase.get() + direction * step;

            if (next > 1.0) { next = 1.0 - (next - 1.0); direction = -1.0; }
            else if (next < 0.0) { next = -next; direction = +1.0; }

            phase.set(next);
            applyBorder(next);
        }

        private void applyBorder(double ph) {
            Paint stroke = buildGradient(ph, p);
            Border border = new Border(new BorderStroke(
                    stroke,
                    BorderStrokeStyle.SOLID,
                    p.radii,
                    new BorderWidths(p.borderWidth)
            ));
            region.setBorder(border);
        }

        public void stopAndClear() {
            timeline.stop();
            region.setBorder(null);
            if (p.glow != null) region.setEffect(null);
        }
        public void pause() { timeline.pause(); }
        public void play()  { timeline.play();  }
    }

    private final Params params;
    private final Map<Region, Handle> handles = new IdentityHashMap<>();

    private NeonBorderAnimator(Params params) { this.params = params; }

    public static NeonBorderAnimator createDefault() {
        Params p = new Params();
        DropShadow ds = new DropShadow();
        ds.setRadius(18);
        ds.setSpread(0.40);
        ds.setColor(Color.web("#6AF0FF", 0.35));
        p.glow = ds;
        return new NeonBorderAnimator(p);
    }

    public static NeonBorderAnimator with(Params params) { return new NeonBorderAnimator(params); }

    public Handle apply(Region region) {
        Handle old = handles.remove(region);
        if (old != null) old.stopAndClear();
        Handle h = new Handle(region, params);
        handles.put(region, h);
        return h;
    }

    // ---------------- intern ----------------

    private static Paint buildGradient(double phase01, Params p) {
        final int n = Math.max(1, p.stopCount);
        final double start = Math.min(p.hueStart, p.hueEnd);
        final double end   = Math.max(p.hueStart, p.hueEnd);
        final double hueRange = end - start;

        // Globaler (zeitlicher) Hue innerhalb der Grenzen (Ping-Pong)
        final double baseHue = start + hueRange * phase01;

        // Räumlicher Hue-Anteil: begrenzt durch spatialHueFractionOfRange und geclampt auf [start..end]
        final double spatialAmp = clamp01(p.spatialHueFractionOfRange) * hueRange;

        Stop[] stops = new Stop[n + 1];

        for (int i = 0; i <= n; i++) {
            // "Lampchen"-Grundposition 0..1
            double base = i / (double) n;

            // Wandernde Stop-Position (0..1), zentriert und begrenzt
            double pos = clamp01(base + (phase01 - 0.5) * clamp01(p.travelAmount));

            // Helligkeits-Puls für Glüh-Effekt
            double pulse = 0.5 + 0.5 * Math.sin((base + phase01) * 2 * Math.PI);
            double bright = lerp(p.minBrightness, p.maxBrightness, pulse);

            // ---- NEU: räumlicher Hue-Verlauf entlang der Länge ----
            double spatialOffset = (p.enableSpatialHueGradient ? (base - 0.5) * 2.0 : 0.0); // -1..+1
            double hue = baseHue + spatialOffset * (spatialAmp * 0.5); // um baseHue herum verteilen
            hue = clamp(hue, start, end); // niemals Grenzen verlassen

            Color c = Color.hsb(hue, p.saturation, clamp01(bright));
            stops[i] = new Stop(pos, c);
        }

        // REPEAT sorgt fürs „Durchlaufen“ der Stop-Positionen ohne visuelle Brüche an den Rändern
        return new LinearGradient(0, 0, 1, 0, true, CycleMethod.REPEAT, stops);
    }

    private static double clamp01(double v) { return Math.max(0.0, Math.min(1.0, v)); }
    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }
    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }
}

