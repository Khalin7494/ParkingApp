package com.example.myparkingfx;

/**
 Diese Hilfsklasse ist erforderlich, um eine JavaFX-Anwendung aus einem mit dem Maven-Shade-Plugin
 erstellten „Fat-Jar“ korrekt auszuführen.
 */
public class Launcher {
    public static void main(String[] args) {
        Application.main(args);
    }
}