package com.example.chezmopi;

import javafx.application.Application;
import javafx.stage.Stage;
import com.example.chezmopi.controller.SplashController;
import com.example.chezmopi.utils.DatabaseManager;

/**
 * Main entry point — matches the IntelliJ JavaFX Maven template.
 * Boots the database then launches the Splash screen.
 */
public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DatabaseManager.setup();
        new SplashController(stage).show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
