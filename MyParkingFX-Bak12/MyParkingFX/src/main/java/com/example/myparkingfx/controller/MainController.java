package com.example.myparkingfx.controller;

import com.example.myparkingfx.ui.UIHelper;
import com.example.myparkingfx.view.MessageWindow;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import parkhaus.Administrator;
import parkhaus.Parkhaus;
import parkhaus.Position;

import com.example.myparkingfx.anim.NeonBorderAnimator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.*;
import javafx.scene.shape.Line;

import java.io.IOException;

public class MainController {

    private static final String STYLESHEET_PATH = "/com/example/myparkingfx/style.css";

    @FXML
    private Label currentParkHouseTextLabel;

    @FXML
    private TextField searchNumberplateFiled;

    @FXML
    private Button serachNumberplateAbortButton;

    @FXML
    private Button serachNumberplateButton;

    @FXML
    private Label welcomeText;

    @FXML
    private Button addFloorButton;

    @FXML
    private Button addParkingSpaceButton;

    @FXML
    private Button decreasePickedFloorButton;

    @FXML
    private TextField floorSelectionTextFiled;

    @FXML
    private Button increasePickedFloorButton;

    @FXML
    private Button showCurrentFloorButton;

    @FXML
    private Button subFloorButton;

    @FXML
    private Button subParkingSpaceButton;

    @FXML
    private StackPane stackPane, stackPane1, stackPane2;

    @FXML
    private Line statusVievTopLine;

    @FXML
    private Line statusViewBottomLine;

    @FXML
    private Line toolBarTopLine;

    @FXML
    private Label statusHeadLineTextLabel;

    @FXML
    private Pane statusViewPane;

    @FXML
    private Label freeParkingSpaceTextLabel;

    @FXML
    private Label selectedFloorTextLabel;

    @FXML
    private Label selectedParkHouseTextLabel;

    // In diesem Feld wird das Hauptobjekt mit Geschäftslogik gespeichert.
    private Parkhaus parkhaus;
    // Dieses Feld enthält das Administratorobjekt
    private Administrator administrator;

    @FXML
    private MenuItem statusMenuItem;

    @FXML
    private MenuItem aboutMenuItem;

    @FXML
    public void initialize() {
        UIHelper.setupMainController(this);

        this.parkhaus = new Parkhaus(1);
        this.administrator = new Administrator("Admin", this.parkhaus);
        updateUI();
        floorSelectionTextFiled.setText("1");
    }

    @FXML
    void onAboutAction(ActionEvent event) {
        try {
            // Bild aus dem Ordner laden.
            // getClass().getResourceAsStream() ist eine robuste Methode zum Laden von Ressourcen, die auch nach dem Verpacken in ein JAR funktioniert.
            Image aboutImage = new Image(getClass().getResourceAsStream("/images/team_room4.png"));

            if (aboutImage.isError()) {
                throw new IOException("Bild konnte nicht geladen werden: " + aboutImage.getException().getMessage());
            }

            ImageView imageView = new ImageView(aboutImage);
            imageView.setPreserveRatio(true); // Seitenverhältnis des Bildes beibehalten.
            imageView.setFitWidth(500); // Breite für große Bilder begrenzen.


            StackPane pane = new StackPane(imageView);
            pane.getStyleClass().add("credits-window");

            Scene scene = new Scene(pane);
            scene.getStylesheets().add(getClass().getResource(STYLESHEET_PATH).toExternalForm());

            Stage aboutStage = new Stage();
            aboutStage.setTitle("About us");
            aboutStage.setScene(scene);

            aboutStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateUI() {
        int anzahlEtagen = parkhaus.getEtagen().size();
        int freieParkplaetze = parkhaus.getAnzahlFreierPlaetze();
        selectedParkHouseTextLabel.setText("Parkhaus: H" + parkhaus.getParkhausId());
        selectedFloorTextLabel.setText(String.format("Etagen insgesamt: %d", anzahlEtagen));
        freeParkingSpaceTextLabel.setText(String.format("Freie Parkplätze insgesamt: %d", freieParkplaetze));
    }

    @FXML
    void onSearchNumberplate(ActionEvent event) {
        String kfz = searchNumberplateFiled.getText();
        if (kfz == null || kfz.trim().isEmpty()) {
            new MessageWindow("Fehler", "Bitte geben Sie ein Kennzeichen ein.", 350, 100, STYLESHEET_PATH, null).show();
            return;
        }

        Position pos = administrator.sucheFahrzeug(kfz);

        if (pos != null) {
            String message = String.format("Fahrzeug %s gefunden:\nEtage: %s, Parkplatz: %d",
                    kfz, pos.getEtageNummer(), pos.getParkplatzNummer());
            new MessageWindow("Fahrzeug gefunden", message, 400, 120, STYLESHEET_PATH, null).show();
        } else {
            new MessageWindow("Information", "Fahrzeug mit Kennzeichen\n" + kfz + " nicht gefunden.", 400, 120, STYLESHEET_PATH, null).show();
        }
    }



    // // // // // // // //   // // // // // // // //   // // // // // // // //
    // // // // // // // // M-E-N-U B-A-R // // // // // // // //


    @FXML
    void onSearchNumberplateAbort(ActionEvent event) {
        searchNumberplateFiled.clear();
    }

    @FXML
    void onActionStatus(ActionEvent event) {
        System.out.println("Hello Menu Item");

        MessageWindow window1 = new MessageWindow(
                "Parking Status",
                "Freie Parkplätze: " + parkhaus.getAnzahlFreierPlaetze(),
                300, 100,
                STYLESHEET_PATH,
                "status-window"
        );
        window1.show();
    }

    @FXML
    void onAddFloorButton(ActionEvent event) {
        administrator.fuegeEtageHinzu();
        updateUI();
    }

    @FXML
    void onAddParkingSpaceButton(ActionEvent event) {
        String etageNummer = floorSelectionTextFiled.getText();
        if(isEtageInputInvalid(etageNummer)) return;

        administrator.fuegeParkplatzHinzu(etageNummer);
        updateUI();
    }

    @FXML
    void onDecreasePickedFloorButton(ActionEvent event) {
       try {
           int currentEtage = Integer.parseInt(floorSelectionTextFiled.getText());
           if (currentEtage > 1) {
               floorSelectionTextFiled.setText(String.valueOf(currentEtage - 1));
           }
       } catch (NumberFormatException e) {
           new MessageWindow("Fehler", "Ungültige Eingabe im Etagenfeld", 350, 100, STYLESHEET_PATH, null).show();
       }
    }

    @FXML
    void onIncreasePickedFloorButton(ActionEvent event) {
        try {
            int currentEtage = Integer.parseInt(floorSelectionTextFiled.getText());
            int totalEtagen = parkhaus.getEtagen().size();
            if (totalEtagen > 0 && currentEtage < totalEtagen) {
                floorSelectionTextFiled.setText(String.valueOf(currentEtage + 1));
            }
        } catch (NumberFormatException e) {
            new MessageWindow("Fehler", "Ungültige Eingabe im Etagenfeld", 350, 100, STYLESHEET_PATH, null).show();
        }
    }

    @FXML
    void onSubFloorButton(ActionEvent event) {
        if (parkhaus.getEtagen().isEmpty()) {
            new MessageWindow("Fehler", "Es gibt keine Etagen zum Entfernen.", 350, 100, STYLESHEET_PATH, null).show();
            return;
        }
        boolean erfolg = administrator.entferneLetzteEtage();
        if (erfolg) {
            updateUI();
            new MessageWindow("Erfolg", "Die oberste Etage wurde entfernt.", 350, 100, STYLESHEET_PATH, null).show();
        } else {
            new MessageWindow("Information", "Keine Etage zum Entfernen gefunden.", 350, 100, STYLESHEET_PATH, null).show();
        }
    }

    @FXML
    void onSubParkingSpaceButton(ActionEvent event) {
        String etageNummer = floorSelectionTextFiled.getText();
        if (isEtageInputInvalid(etageNummer)) return;

        // Hier wäre eine Prüfung sinnvoll, ob auf der Etage überhaupt Parkplätze vorhanden sind
        boolean erfolg = administrator.entferneLetztenParkplatz(etageNummer);
        if (erfolg) {
            updateUI();
        } else {
            new MessageWindow("Information", "Kein Parkplatz zum Entfernen gefunden.", 350, 100, STYLESHEET_PATH, null).show();
        }
    }

    private boolean isEtageInputInvalid(String etageNummer) {
        if (etageNummer == null || etageNummer.trim().isEmpty()) {
            new MessageWindow("Fehler", "Bitte geben Sie eine Etagen-Nummer ein.", 350, 100, STYLESHEET_PATH, null).show();
            return true;
        }
        return false;
    }

    // // // Getter für UIHelper-Klasse // // //

    public StackPane getStackPane() { return stackPane; }
    public StackPane getStackPane1() { return stackPane1; }
    public StackPane getStackPane2() { return stackPane2; }

    public Label getCurrentParkHouseTextLabel() {
        return currentParkHouseTextLabel;
    }

    public TextField getSearchNumberplateFiled() {
        return searchNumberplateFiled;
    }

    public Button getSerachNumberplateAbortButton() {
        return serachNumberplateAbortButton;
    }

    public Button getSerachNumberplateButton() {
        return serachNumberplateButton;
    }

    public Label getWelcomeText() {
        return welcomeText;
    }

    public Button getAddFloorButton() {
        return addFloorButton;
    }

    public Button getAddParkingSpaceButton() {
        return addParkingSpaceButton;
    }

    public Button getDecreasePickedFloorButton() {
        return decreasePickedFloorButton;
    }

    public TextField getFloorSelectionTextFiled() {
        return floorSelectionTextFiled;
    }

    public Button getIncreasePickedFloorButton() {
        return increasePickedFloorButton;
    }

    public Button getShowCurrentFloorButton() {
        return showCurrentFloorButton;
    }

    public Button getSubFloorButton() {
        return subFloorButton;
    }

    public Button getSubParkingSpaceButton() {
        return subParkingSpaceButton;
    }

    public Line getStatusVievTopLine() {
        return statusVievTopLine;
    }

    public Line getStatusViewBottomLine() {
        return statusViewBottomLine;
    }

    public Line getToolBarTopLine() {
        return toolBarTopLine;
    }

    public Label getStatusHeadLineTextLabel() {
        return statusHeadLineTextLabel;
    }

    public Pane getStatusViewPane() {
        return statusViewPane;
    }
}