package com.restaurant;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Application entry point — launches the JavaFX stage.
 */
public class Main extends Application {

    public static final String APP_TITLE   = "La Tavola — Restaurant Ordering";
    public static final int    MIN_WIDTH   = 1100;
    public static final int    MIN_HEIGHT  = 720;

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/restaurant/main.fxml"));

        Scene scene = new Scene(loader.load(), 1280, 800);

        // Load global stylesheet
        scene.getStylesheets().add(
            Objects.requireNonNull(
                getClass().getResource("/com/restaurant/styles.css")
            ).toExternalForm()
        );

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setMinWidth(MIN_WIDTH);
        primaryStage.setMinHeight(MIN_HEIGHT);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
