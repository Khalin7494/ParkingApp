# Parking Management System (ParkingApp)

A simple console simulator for managing a parking garage. This project demonstrates basic principles of Object-Oriented Programming (OOP) in Java, as well as database interaction to persist the parking garage's state.

## Core Features

*   **Parking Garage Administration:**
    *   Add floors and parking spots.
    *   Find a vehicle by its license plate.
*   **Parking Management:**
    *   Assign a parking spot to an arriving vehicle.
    *   Free up a spot when a vehicle leaves.
    *   Track the number of available spots.
*   **Database Interaction:**
    *   The state of the parking garage (floors, spots, parked vehicles) is loaded from and saved to a database.

## Project Structure

*   `src/main/java/parkhaus/`: Main application source code.
    *   `Main.java`: Entry point for the console version demonstration.
    *   `Application.java`: Entry point for launching the Graphical User Interface (GUI).
    *   `Parkhaus.java`: The main class representing the parking garage and managing the core logic.
    *   `Administrator.java`: Class responsible for administrative actions.
    *   `Fahrzeug.java`: Class representing a vehicle.
    *   `Etage.java`, `Parkplatz.java`, `Position.java`: Classes modeling the parking garage structure.
    *   `DatabaseHelper.java`: Helper class for database operations.
*   `sql/`: Folder with scripts for database setup.

## How to Run (Console Version)

1.  **Database Setup:**
    *   The project uses **Oracle Database XE**.
    *   Execute the SQL scripts from the `/sql` folder to create the user, tables, and initial data.
    *   Ensure that the connection details (URL, USER, PASSWORD) in the `src/main/java/parkhaus/DatabaseHelper.java` file match your configuration.

2.  **Build and Run:**
    *   Compile the project using your favorite IDE (IntelliJ IDEA, Eclipse) or with Maven/Gradle.
    *   Run the `main` method in the `parkhaus.Main` class. You will see a demonstration of the core functionality in the console.

## Graphical User Interface (GUI)

After demonstrating the project's functionality via the `main` method in `Main.java`, you can launch the graphical user interface.

1.  **Launch:**
    *   Run the `main` method in the `Application.java` class.

2.  **Login:**
    *   **Login:** `admin`
    *   **Password:** `1234`

> **Note:** A full-fledged authentication and authorization system is not implemented in this project. The provided credentials are for accessing the demonstration interface.