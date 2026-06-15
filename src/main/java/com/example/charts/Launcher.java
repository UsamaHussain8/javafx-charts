package com.example.charts;

/**
 * Plain (non-{@code Application}) entry point used as the fat-jar / jpackage main class.
 *
 * <p>When a class that extends {@code javafx.application.Application} is launched directly
 * from a shaded jar, the JVM throws "JavaFX runtime components are missing" because JavaFX
 * is on the classpath rather than the module path. Bootstrapping through this thin wrapper
 * sidesteps that module check, so one fat jar runs everywhere.</p>
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
