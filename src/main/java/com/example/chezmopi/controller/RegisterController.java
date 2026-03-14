package com.example.chezmopi.controller;

import com.example.chezmopi.utils.DatabaseManager;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class RegisterController {

    private final Stage stage;

    public RegisterController(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/chezmopi/register-view.fxml"));
            loader.setController(this);
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.setTitle("Chez Mopi — Create Account");
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML private TextField     fullNameField;
    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private ComboBox<String> roleBox;
    @FXML private Label         statusLabel;

    @FXML
    public void initialize() {
        roleBox.getItems().addAll("staff", "admin");
        roleBox.getSelectionModel().selectFirst();
        statusLabel.setText("");
    }

    @FXML
    public void onRegisterClick() {
        String name = fullNameField.getText().trim();
        String user = usernameField.getText().trim();
        String pass = passwordField.getText().trim();
        String conf = confirmField.getText().trim();
        String role = roleBox.getValue();

        if (name.isEmpty() || user.isEmpty() || pass.isEmpty() || conf.isEmpty()) {
            setStatus("⚠  Please fill in all fields.", false); return;
        }
        if (user.length() < 3) {
            setStatus("⚠  Username must be at least 3 characters.", false); return;
        }
        if (pass.length() < 6) {
            setStatus("⚠  Password must be at least 6 characters.", false); return;
        }
        if (!pass.equals(conf)) {
            setStatus("⚠  Passwords do not match.", false); return;
        }

        String result = DatabaseManager.registerUser(user, pass, name, role);
        switch (result) {
            case "SUCCESS" -> {
                setStatus("✅  Account created! Redirecting...", true);
                PauseTransition delay = new PauseTransition(Duration.millis(1200));
                delay.setOnFinished(ev -> new LoginController(stage).show());
                delay.play();
            }
            case "EXISTS" -> setStatus("⚠  Username already taken.", false);
            default       -> setStatus("⚠  Error: " + result, false);
        }
    }

    @FXML
    public void onBackClick() {
        new LoginController(stage).show();
    }

    private void setStatus(String msg, boolean ok) {
        statusLabel.setText(msg);
        statusLabel.setTextFill(Color.web(ok ? "#27AE60" : "#C0392B"));
    }
}
