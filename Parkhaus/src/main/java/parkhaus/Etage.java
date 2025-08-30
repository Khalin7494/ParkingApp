package parkhaus;

import java.util.ArrayList;
import java.util.List;

public class Etage {

    private String etageNummer;
    private List<Parkplatz> parkplaetze;

    public Etage(String etageNummer, List<Parkplatz> parkplaetze) {
        this.etageNummer = etageNummer;
        this.parkplaetze = new ArrayList<>(parkplaetze);
    }

    public String getEtageNummer() {
        return etageNummer;
    }

    public List<Parkplatz> getParkplaetze() {
        return new ArrayList<>(parkplaetze);
    }

    public int getFreieParkplaetze(){
        int counter = 0;
        for (Parkplatz parkplatz : parkplaetze) {
            if (parkplatz.istFrei()){
                counter++;
            }
        }
        return counter;
    }

    public Parkplatz findeFreienParkplatz(){
        for (int i = 0; i < parkplaetze.size(); i++) {
            if (parkplaetze.get(i).istFrei()){
                return parkplaetze.get(i);
            }
        }
        return null;
    }
}
