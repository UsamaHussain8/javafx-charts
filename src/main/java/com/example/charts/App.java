package com.example.charts;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * JavaFX entry point. Two tabs so you can compare the same live feed rendered by the
 * built-in LineChart vs a hand-drawn Canvas.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        Tab lineTab = new Tab("LineChart", new LiveLineChart());
        lineTab.setClosable(false);

        Tab canvasTab = new Tab("Canvas", new LiveCanvasChart());
        canvasTab.setClosable(false);

        TabPane tabs = new TabPane(lineTab, canvasTab);

        stage.setScene(new Scene(tabs, 900, 560));
        stage.setTitle("Live Charts — LineChart vs Canvas");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
