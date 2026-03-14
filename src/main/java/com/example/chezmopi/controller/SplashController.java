package com.example.chezmopi.controller;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class SplashController {

    private final Stage stage;

    @FXML private Rectangle progressBar;
    @FXML private Label loadingLabel;

    public SplashController(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/chezmopi/splash-view.fxml"));
            loader.setController(this);
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.setTitle("Chez Mopi");
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize() {
        Timeline barAnim = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(progressBar.widthProperty(), 0)),
            new KeyFrame(Duration.millis(3200),
                new KeyValue(progressBar.widthProperty(), 280, Interpolator.EASE_BOTH))
        );
        barAnim.play();

        PauseTransition wait = new PauseTransition(Duration.millis(3800));
        wait.setOnFinished(e -> new LoginController(stage).show());
        wait.play();
    }
}
