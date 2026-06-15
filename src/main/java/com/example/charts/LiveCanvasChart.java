package com.example.charts;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

/**
 * Option B — a manually drawn {@link Canvas}.
 *
 * <p>Immediate-mode drawing: no per-point nodes, just one polyline stroke per frame.
 * Scales to tens of thousands of points and tolerates weak GPUs far better than
 * {@link LiveLineChart}. The trade-off: you draw your own axes/scaling (a minimal
 * y-axis auto-scale and gridless plot are shown here).</p>
 */
public class LiveCanvasChart extends Pane {

    private static final int WINDOW = 2000; // canvas handles many more points cheaply

    private final DataSource source = new DataSource();
    private final Canvas canvas = new Canvas();
    private final double[] ring = new double[WINDOW]; // fixed-size ring buffer, O(1) inserts
    private final double[] pull = new double[512];    // per-frame drain scratch
    private long count = 0;                            // total samples ever seen

    public LiveCanvasChart() {
        getChildren().add(canvas);
        // canvas tracks the pane size so it resizes with the window
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());

        source.start();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                int n = source.drainInto(pull);
                for (int i = 0; i < n; i++) {
                    ring[(int) (count % WINDOW)] = pull[i];
                    count++;
                }
                draw();
            }
        }.start();
    }

    private void draw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#fbfbfd"));
        g.fillRect(0, 0, w, h);

        int len = (int) Math.min(count, WINDOW);
        if (len < 2) return;
        long start = count - len;

        // auto-scale Y to the visible window
        double min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
        for (int i = 0; i < len; i++) {
            double v = ring[(int) ((start + i) % WINDOW)];
            if (v < min) min = v;
            if (v > max) max = v;
        }
        double pad = (max - min) * 0.1 + 1e-9;
        min -= pad;
        max += pad;
        double range = max - min;

        g.setStroke(Color.web("#2d7dd2"));
        g.setLineWidth(1.5);
        g.beginPath();
        for (int i = 0; i < len; i++) {
            double v = ring[(int) ((start + i) % WINDOW)];
            double px = w * i / (len - 1);
            double py = h - (v - min) / range * h;
            if (i == 0) g.moveTo(px, py);
            else g.lineTo(px, py);
        }
        g.stroke();
    }
}
