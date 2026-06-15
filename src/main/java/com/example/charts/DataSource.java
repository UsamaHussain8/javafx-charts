package com.example.charts;

import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Background producer. Simulates a stock price with a random walk and emits one
 * sample every {@link #PERIOD_MS} ms on its own daemon thread — exactly the cadence
 * your real 40 ms ethernet feed will have. It NEVER touches the JavaFX scene graph;
 * the UI pulls finished samples off the queue on the FX thread.
 */
public class DataSource {

    /** 40 ms = 25 Hz, matching the future ethernet feed. */
    public static final long PERIOD_MS = 40;

    private final ConcurrentLinkedQueue<Double> buffer = new ConcurrentLinkedQueue<>();
    private final Random rnd = new Random();
    private volatile boolean running = false;
    private Thread thread;
    private double price = 100.0;

    public void start() {
        if (running) return;
        running = true;
        thread = new Thread(this::loop, "data-source");
        thread.setDaemon(true); // dies with the JVM; no explicit shutdown needed
        thread.start();
    }

    public void stop() {
        running = false;
    }

    private void loop() {
        long next = System.nanoTime();
        while (running) {
            // random-walk step, with a gentle pull back toward 100 so it doesn't drift away
            price += rnd.nextGaussian() * 0.5 - (price - 100.0) * 0.001;
            buffer.add(price);

            next += PERIOD_MS * 1_000_000L;
            long sleepNs = next - System.nanoTime();
            if (sleepNs > 0) {
                try {
                    Thread.sleep(sleepNs / 1_000_000L, (int) (sleepNs % 1_000_000L));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            } else {
                next = System.nanoTime(); // we fell behind; resync instead of busy-spinning
            }
        }
    }

    /** Pull a single value, or {@code null} if none are queued. */
    public Double poll() {
        return buffer.poll();
    }

    /**
     * Drain up to {@code out.length} queued samples into {@code out}.
     * @return the number of samples written.
     */
    public int drainInto(double[] out) {
        int n = 0;
        Double v;
        while (n < out.length && (v = buffer.poll()) != null) {
            out[n++] = v;
        }
        return n;
    }
}
