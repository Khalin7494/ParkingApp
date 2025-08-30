package com.example.myparkingfx;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import parkhaus.DatabaseHelper;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public class Application extends javafx.application.Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Application.class.getResource("login.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("MyParking");
        stage.setScene(scene);

        stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/example/myparkingfx/graphics/icon32x32.png"))));

        stage.show();
    }

    @Override
    public void stop() throws Exception {
        DatabaseHelper.getInstance().disconnect();
        super.stop();
    }

    public static void main(String[] args) {
        launch();
    }

}