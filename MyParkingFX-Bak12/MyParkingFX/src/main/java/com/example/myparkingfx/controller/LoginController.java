package com.example.myparkingfx.controller;

import com.example.myparkingfx.ui.UIHelper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class LoginController {

    @FXML
    private Button loginButton;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField usernameField;

    // // // Getter für UIHelper-Klasse // // //
    public Button getLoginButton() {
        return loginButton;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }

    public TextField getUsernameField() {
        return usernameField;
    }

    @FXML
    void onLoginButton(ActionEvent e) {
        handleLogin();
    }

    @FXML
    private void initialize() {
        //loginButton.setOnAction(e -> handleLogin());

        UIHelper.setupLoginController(this);
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if ("admin".equals(username) && "1234".equals(password)) {
            try {
                // Lade main.fxml
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/myparkingfx/main.fxml"));

                Parent root = fxmlLoader.load();

                // Hole aktuelle Stage
                Stage stage = (Stage) loginButton.getScene().getWindow();

                // Ersetze Szene
                Scene mainScene = new Scene(root);
                stage.setScene(mainScene);
                stage.setTitle("MyParking - Administration");
                stage.show();

            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Fehler", "Hauptfenster konnte nicht geladen werden.");
            }
        } else {
            showAlert("Login fehlgeschlagen", "Benutzername oder Passwort ist falsch.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

