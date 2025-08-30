package parkhaus;

import parkhaus.datenbank.ParkhausRepository;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Parkhaus{

    private final int parkhausId;
    private List<Etage> etagen; //Dieser Status wird aus der Datenbank geladen
    private final ParkhausRepository repository; // Link zum Layer für die Arbeit mit der Datenbank


    public Parkhaus(int parkhausId) {
        this.parkhausId = parkhausId;
        this.repository = new ParkhausRepository();
        // Wenn ein Objekt erstellt wird, lädt es seinen Status aus der Datenbank selbst.
        ladeZustandNeu();
    }

    public List<Etage> getEtagen() {
        return new ArrayList<>(etagen);
    }

    public int getParkhausId() {
        return parkhausId;
    }

    public boolean addEtage(){
        Etage neueEtage = repository.addEtage(this.parkhausId);
        if(neueEtage != null){
            ladeZustandNeu();
            return true;
        }
        return false;
    }

    public boolean addParkplatz(String etageNummer) {
        boolean success = repository.addParkplatz(this.parkhausId, etageNummer) != null;
        if (success){
            ladeZustandNeu();
            return true;
        }
        return false;
    }

    public boolean removeEtage() {
        boolean success = repository.entEtage(this.parkhausId);
        if (success) {
            ladeZustandNeu();
        }
        return success;
    }

    public boolean removeParkplatz(String etageNummer) {
        boolean success = repository.entParkplatz(this.parkhausId, etageNummer);
        if (success) {
            ladeZustandNeu();
        }
        return success;
    }

    public boolean hatFreienPlatz(){
        return getAnzahlFreierPlaetze() > 0;
    }

    public boolean parkplatzZuweisen(Fahrzeug fahrzeug){
        boolean success = repository.parkplatzZuweisen(fahrzeug, this.parkhausId);
        if (success) {
            // Um den Zustand im Speicher konsistent zu halten, muss er neu geladen werden.
            ladeZustandNeu();
        }
        return success;
    }

    public int getAnzahlFreierPlaetze(){
        return repository.getAnzahlFreierPlaetze(this.parkhausId);
    }

    public boolean entferneFahrzeug(Fahrzeug fahrzeug){
        boolean success = repository.entferneFahrzeug(fahrzeug,this.parkhausId);
        if(success){
            // Wir laden den Zustand neu, um die Änderungen widerzuspiegeln
            ladeZustandNeu();
        }
        return success;
    }

    public Position sucheFahrzeug(String kfzKennzeichen){
        return repository.sucheFahrzeug(kfzKennzeichen, this.parkhausId);
    }

    // Hilfsmethode zum Neuladen des Zustandes aus der Datenbank.
    private void ladeZustandNeu() {
        try {
            this.etagen = repository.ladeEtagenFuerParkhaus(this.parkhausId);
        } catch (SQLException e) {
            throw new RuntimeException("Der Zustand konnte nicht aus der Datenbank neu geladen werden.", e);
        }
    }
}
