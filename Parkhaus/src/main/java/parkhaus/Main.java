package parkhaus;

public class Main {
    public static void main(String[] args) {
        // Der try-finally-Block stellt sicher, dass die Datenbankverbindung am Ende immer geschlossen wird.
        try {
            // Eine echte Anwendung geht davon aus, dass die Datenbank bereits existiert und konfiguriert ist.
            // Für eine saubere Demo sollte die DB manuell oder durch ein separates Skript vorbereitet werden.

            // Wir erstellen ein Java-Objekt, das das in der Datenbank bereits existierende Parkhaus mit ID-1 repräsentiert.
            // Der Konstruktor lädt automatisch den Zustand (Etagen, Parkplätze) aus der Datenbank.
            Parkhaus meinParkhaus = new Parkhaus(1);
            System.out.println("Parkhaus " + meinParkhaus.getParkhausId() + " wurde geladen.");

            System.out.println("\n--- Administrator übernimmt die Verwaltung ---");
            Administrator admin = new Administrator("Hans Schmidt", meinParkhaus);

            // Der Administrator fügt Etagen und Parkplätze hinzu
            System.out.println("\nAdministrator fügt 2 Etagen hinzu...");
            admin.fuegeEtageHinzu(); // Etage 1
            admin.fuegeEtageHinzu(); // Etage 2

            System.out.println("\nAdministrator fügt Parkplätze hinzu...");
            admin.fuegeParkplatzHinzu("1"); // Parkplatz 1 auf Etage 1
            admin.fuegeParkplatzHinzu("1"); // Parkplatz 2 auf Etage 1
            admin.fuegeParkplatzHinzu("2"); // Parkplatz 1 auf Etage 2

            System.out.println("\n--- Ein normaler Tag im Parkhaus ---");
            System.out.println("Anzahl freier Plätze: " + meinParkhaus.getAnzahlFreierPlaetze()); // Erwartet: 3

            Fahrzeug auto1 = new Fahrzeug("M-AN-1234");
            Fahrzeug auto2 = new Fahrzeug("MAN-1111");
            System.out.println("Fahrzeug " + auto1.getKfzKennzeichen() + " versucht zu parken...");
            if (meinParkhaus.parkplatzZuweisen(auto1)) {
                System.out.println("Parken erfolgreich!");
            }
            System.out.println("Fahrzeug " + auto2.getKfzKennzeichen() + " versucht zu parken...");
            if (meinParkhaus.parkplatzZuweisen(auto2)) {
                System.out.println("Parken erfolgreich!");
            }
            System.out.println("Anzahl freier Plätze: " + meinParkhaus.getAnzahlFreierPlaetze()); // Erwartet: 1

            System.out.println("\n--- Fahrzeugsuche ---");
            Position pos = admin.sucheFahrzeug("M-AN-1234");
            if (pos != null) {
                System.out.println("Fahrzeug M-AN-1234 gefunden auf Etage " + pos.getEtageNummer() + ", Platz " + pos.getParkplatzNummer());
            } else {
                System.out.println("Fahrzeug M-AN-1234 nicht gefunden.");
            }

            System.out.println("\nFahrzeug verlässt das Parkhaus");
            System.out.println("Freie Plätze vor dem Ausparken: " + meinParkhaus.getAnzahlFreierPlaetze());

            System.out.println("Fahrzeug " + auto1.getKfzKennzeichen() + " fährt aus...");
            boolean erfolg = meinParkhaus.entferneFahrzeug(auto1);

            if (erfolg) {
                System.out.println("Fahrzeug erfolgreich entfernt. Parkplatz ist wieder frei.");
            } else {
                System.out.println("Fehler: Fahrzeug konnte nicht entfernt werden.");
            }

            System.out.println("Freie Plätze nach dem Ausparken: " + meinParkhaus.getAnzahlFreierPlaetze());
        } catch (Exception e) {
            System.err.println("Ein unerwarteter Fehler ist während der Demonstration aufgetreten:");
            e.printStackTrace();
        } finally {
            // Dieser Block wird immer ausgeführt, um die Verbindung sicher zu schließen,egal ob ein Fehler aufgetreten ist oder nicht.
            DatabaseHelper.getInstance().disconnect();
        }
    }
}