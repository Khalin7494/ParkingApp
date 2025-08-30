package com.example.myparkingfx.ui;

import com.example.myparkingfx.anim.BrightnessPulse;
import com.example.myparkingfx.anim.NeonBorderAnimator;
import com.example.myparkingfx.anim.NeonLineAnimator;
import com.example.myparkingfx.controller.LoginController;
import com.example.myparkingfx.controller.MainController;
import javafx.scene.control.Button;

public class UIHelper {
    public static void setupMainController(MainController controller) {
        // Hier kannst du ALLE Anpassungen zentral schreiben:

        NeonBorderAnimator animator = NeonBorderAnimator.createDefault();

        // Zugriff über Getter aus dem Controller
        animator.apply(controller.getStackPane());
        animator.apply(controller.getStackPane1());
        animator.apply(controller.getStackPane2());

        // LineAnimator anwenden
        NeonLineAnimator lineAnimator = NeonLineAnimator.createDefault();
        NeonLineAnimator.Handle h = lineAnimator.apply(controller.getToolBarTopLine());
        NeonLineAnimator.Handle h1 = lineAnimator.apply(controller.getStatusVievTopLine());
        NeonLineAnimator.Handle h2 = lineAnimator.apply(controller.getStatusViewBottomLine());

        // Breite der Linien an responsives Element binden (mit Pane geht's - nicht mit TextLabel)
        // Pane-Attribute in fxml setzen: maxWidth="Infinity" HBox.hgrow="ALWAYS"
        controller.getToolBarTopLine().endXProperty().bind(controller.getStatusViewPane().widthProperty());
        controller.getStatusVievTopLine().endXProperty().bind(controller.getStatusViewPane().widthProperty());
        controller.getStatusViewBottomLine().endXProperty().bind(controller.getStatusViewPane().widthProperty());


        // // // LineAnimator konfigurieren: // // //

        /*
        NeonLineAnimator.Params p = new NeonLineAnimator.Params();
        p.strokeWidth = 5.0;
        p.stopCount = 1;
        p.enableSpatialHueGradient = true;
        NeonLineAnimator customAnimator = NeonLineAnimator.with(p);
        customAnimator.apply(line);
        */

        // // //   // // //


    }

    public static void setupLoginController(LoginController controller) {
        Button loginButton = controller.getLoginButton();

        // Variante A: Gesamter Button (Hintergrund + Text) pulsiert
        BrightnessPulse.attach(loginButton, 0.4, 4.0);

        // Hintergrundfarbe per CSS-Style setzen
        loginButton.setStyle(
                "-fx-background-color: #3498db; " + // Blau
                        "-fx-text-fill: white;"             // Textfarbe weiß
        );
    }
}

