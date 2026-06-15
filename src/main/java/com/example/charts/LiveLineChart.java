package com.example.charts;

import javafx.animation.AnimationTimer;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.BorderPane;

/**
 * Option A — the built-in JavaFX {@link LineChart}.
 *
 * <p>Convenient (free axes, grid, CSS) but it is a <em>retained</em> scene graph: every
 * data point is a node, so we keep it lean with {@code animated=false},
 * {@code createSymbols=false}, a rolling window, and a single trim per frame.</p>
 */
public class LiveLineChart extends BorderPane {

    /** Keep the last 500 points (~20 s at 25 Hz). */
    private static final int WINDOW = 500;

    private final DataSource source = new DataSource();
    private final XYChart.Series<Number, Number> series = new XYChart.Series<>();
    private long x = 0; // monotonically increasing sample index

    public LiveLineChart() {
        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("sample");
        yAxis.setLabel("price");
        xAxis.setForceZeroInRange(false);
        yAxis.setForceZeroInRange(false);
        xAxis.setAutoRanging(false); // we scroll the window ourselves -> smooth, no tick jitter

        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setAnimated(false);      // CRITICAL: per-update animation destroys live performance
        chart.setCreateSymbols(false); // no per-point dot nodes -> far cheaper to render
        chart.setLegendVisible(false);
        chart.getData().add(series);
        setCenter(chart);

        source.start();

        // Runs on the FX thread at the render rate (~60 fps), decoupled from the 25 Hz feed.
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                boolean changed = false;
                Double v;
                while ((v = source.poll()) != null) {       // batch: take everything since last frame
                    series.getData().add(new XYChart.Data<>(x++, v));
                    changed = true;
                }
                if (!changed) return;

                int over = series.getData().size() - WINDOW;
                if (over > 0) series.getData().remove(0, over); // trim ONCE per frame, not per sample

                xAxis.setLowerBound(Math.max(0, x - WINDOW));
                xAxis.setUpperBound(Math.max(WINDOW, x));
            }
        }.start();
    }
}
