package com.example.myparkingfx.view;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Objects;

public class MessageWindow {
    private final Stage stage;
    private final Label label;
    private final Scene scene;
    private final StackPane root;

    public MessageWindow(String title, String text, int width, int height, String cssFile, String styleId) {
        stage = new Stage();
        label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        root = new StackPane(label);

        // Falls eine styleId gesetzt werden soll → direkt auf Root anwenden
        if (styleId != null && !styleId.isBlank()) {
            root.setId(styleId);
        }

        scene = new Scene(root, width, height);

        // CSS laden, wenn angegeben
        if (cssFile != null && !cssFile.isBlank()) {
            String path = cssFile.startsWith("/") ? cssFile : "/" + cssFile;
            URL url = getClass().getResource(path);
            if (url != null) {
                scene.getStylesheets().add(url.toExternalForm());
            } else {
                System.err.println("⚠️ Could not load stylesheet: " + path);
            }
        }

        stage.setTitle(title);
        stage.setScene(scene);
    }


    public void show() {
        stage.show();
    }

    public void updateText(String newText) {
        label.setText(newText);
    }

    public void setStylesheet(String cssClasspath) {
        scene.getStylesheets().clear();
        if (cssClasspath == null || cssClasspath.isBlank()) return;

        String path = cssClasspath.startsWith("/") ? cssClasspath : "/" + cssClasspath;
        URL url = getClass().getResource(path);
        if (url != null) {
            scene.getStylesheets().add(url.toExternalForm());
        } else {
            System.err.println("⚠️ Could not load stylesheet: " + path);
        }
    }
}