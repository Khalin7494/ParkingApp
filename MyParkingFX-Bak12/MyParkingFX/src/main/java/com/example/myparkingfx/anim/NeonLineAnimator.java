package com.example.myparkingfx.anim;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.*;
import javafx.scene.shape.Line;
import javafx.util.Duration;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Animierter Neon-ColorShift für JavaFX-Lines.
 * Anwendung:
 *   NeonLineAnimator animator = NeonLineAnimator.createDefault();
 *   animator.apply(myLine);
 */
public final class NeonLineAnimator {

    public static final class Params {

        // Musterlänge in px – bleibt konstant, unabhängig von der Linienlänge
        public double patternPeriodPx = 260.0;   // <— anpassen nach Geschmack

        // Optional: "automatische" Lämpchendichte, wenn gewünscht
        public boolean autoStopCount = false;
        public double lampSpacingPx = 40.0;      // Zielabstand pro „Glühpunkt“, nur bei autoStopCount=true


        // Farbbereich: Türkis/Hellblau -> Violett -> Pink
        public double hueStart = 185;
        public double hueEnd   = 325;

        // "Lämpchen"-Dichte (1 = sehr deutlich)
        public int stopCount = 3;

        // Geschwindigkeit (Zyklen pro Sekunde, Ping-Pong)
        public double speedCyclesPerSecond = 0.20;

        // Sättigung/Helligkeit
        public double saturation = 0.95;
        public double minBrightness = 0.72;
        public double maxBrightness = 1.00;

        // Linienstärke
        public double strokeWidth = 3.0;

        // optionales Glow
        public DropShadow glow = null;

        // --- Spatial Gradient ---
        public boolean enableSpatialHueGradient = true;
        public double spatialHueFractionOfRange = 0.60;

        // wie weit die Stops wandern dürfen
        public double travelAmount = 0.80;
    }

    public static final class Handle {
        private double offsetPx = 0.0;

        private final Line line;
        private final Params p;
        private final Timeline timeline;

        private final DoubleProperty phase = new SimpleDoubleProperty(0.0); // 0..1
        private double direction = +1.0;

        private Handle(Line line, Params p) {
            this.line = line;
            this.p = p;

            line.setStrokeWidth(p.strokeWidth);
            if (p.glow != null) line.setEffect(p.glow);

            applyStroke(phase.get());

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

            // Bewegung als Start-Offset entlang der Linie (0..period)
            double period = Math.max(8.0, p.patternPeriodPx);
            offsetPx = next * period * clamp01(p.travelAmount);

            applyStroke(next);
        }


        private void applyStroke(double ph) {
            Paint stroke = buildGradient(ph, p, line, offsetPx);
            line.setStroke(stroke);
        }



        public void stopAndClear() {
            timeline.stop();
            line.setStroke(null);
            if (p.glow != null) line.setEffect(null);
        }
        public void pause() { timeline.pause(); }
        public void play()  { timeline.play(); }
    }

    private final Params params;
    private final Map<Line, Handle> handles = new IdentityHashMap<>();

    private NeonLineAnimator(Params params) { this.params = params; }

    /** Sinnvolle Defaults */
    public static NeonLineAnimator createDefault() {
        Params p = new Params();
        DropShadow ds = new DropShadow();
        ds.setRadius(18);
        ds.setSpread(0.40);
        ds.setColor(Color.web("#6AF0FF", 0.35));
        p.glow = ds;
        return new NeonLineAnimator(p);
    }

    public static NeonLineAnimator with(Params params) { return new NeonLineAnimator(params); }

    /** Effekt auf eine Line anwenden */
    public Handle apply(Line line) {
        Handle old = handles.remove(line);
        if (old != null) old.stopAndClear();
        Handle h = new Handle(line, params);
        handles.put(line, h);
        return h;
    }

    // ---------------- intern ----------------

    private static Paint buildGradient(double phase01, Params p, Line line, double offsetPx) {
        // Richtungsvektor
        double dx = line.getEndX() - line.getStartX();
        double dy = line.getEndY() - line.getStartY();
        double len = Math.hypot(dx, dy);
        if (len < 1e-6) len = 1e-6;
        double ux = dx / len, uy = dy / len;

        // Fester Abschnitt (gekachelt) + Start-Offset
        double period = Math.max(8.0, p.patternPeriodPx);
        double gx0 = line.getStartX() + ux * offsetPx;
        double gy0 = line.getStartY() + uy * offsetPx;
        double gx1 = gx0 + ux * period;
        double gy1 = gy0 + uy * period;

        // Stop-Anzahl (auto oder fix)
        int n = p.autoStopCount
                ? Math.max(1, (int)Math.round(period / Math.max(8.0, p.lampSpacingPx)))
                : Math.max(1, p.stopCount);

        final double h0 = Math.min(p.hueStart, p.hueEnd);
        final double h1 = Math.max(p.hueStart, p.hueEnd);
        final double hueRange = h1 - h0;

        // globaler (zeitlicher) Hue
        final double baseHue = h0 + hueRange * phase01;
        final double spatialAmp = clamp01(p.spatialHueFractionOfRange) * hueRange;

        Stop[] stops = new Stop[n + 1];
        for (int i = 0; i <= n; i++) {
            double t = i / (double)n;             // 0..1
            // **keine** wandernde Stop-Position mehr → nahtlos
            double pos = t;

            // Helligkeitspuls (Lichterketten-Effekt)
            double pulse = 0.5 + 0.5 * Math.sin((t + phase01) * 2 * Math.PI);
            double bright = lerp(p.minBrightness, p.maxBrightness, pulse);

            // räumlicher Hue-Anteil (symmetrisch um 0.5)
            double spatialOffset = (p.enableSpatialHueGradient ? (t - 0.5) * 2.0 : 0.0);
            double hue = baseHue + spatialOffset * (spatialAmp * 0.5);
            hue = clamp(hue, h0, h1);

            stops[i] = new Stop(pos, Color.hsb(hue, p.saturation, clamp01(bright)));
        }

        // WICHTIG: REFLECT → nahtlose Übergänge an den Abschnittsgrenzen
        return new LinearGradient(
                gx0, gy0, gx1, gy1,
                false,                       // user space
                CycleMethod.REFLECT,         // <<< statt REPEAT
                stops
        );
    }



    private static double clamp01(double v) { return Math.max(0.0, Math.min(1.0, v)); }
    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }
    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }
}

