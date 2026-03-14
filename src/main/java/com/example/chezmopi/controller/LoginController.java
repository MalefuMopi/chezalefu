package com.example.chezmopi.controller;

import com.example.chezmopi.utils.DatabaseManager;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class LoginController {

    private final Stage stage;

    public LoginController(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/chezmopi/login-view.fxml"));
            loader.setController(this);
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.setTitle("Chez Mopi — Sign In");
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    @FXML
    public void initialize() {
        errorLabel.setText("");
        passwordField.setOnAction(e -> onLoginClick());
    }

    @FXML
    public void onLoginClick() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("⚠  Please fill in both fields.");
            shake(usernameField);
            return;
        }

        if (DatabaseManager.validateLogin(username, password)) {
            String fullName = DatabaseManager.getFullName(username);
            int    points   = DatabaseManager.getLoyaltyPoints(username);
            new MainController(stage, username, fullName, points).show();
        } else {
            errorLabel.setText("⚠  Incorrect username or password.");
            shake(errorLabel);
        }
    }

    @FXML
    public void onRegisterClick() {
        new RegisterController(stage).show();
    }

    private void shake(javafx.scene.Node node) {
        TranslateTransition t = new TranslateTransition(Duration.millis(55), node);
        t.setFromX(-8); t.setToX(8); t.setCycleCount(6); t.setAutoReverse(true); t.play();
    }
}
