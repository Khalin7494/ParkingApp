package parkhaus;

public class Parkplatz {

    private int platzNummer;
    private boolean istParkplatzFrei;
    private String kfzKennzeichen = "";

    public Parkplatz(int platzNummer) {
        this.platzNummer = platzNummer;
        this.istParkplatzFrei = true;
        this.kfzKennzeichen = "";
    }

    public int getPlatzNummer() {
        return platzNummer;
    }

    public boolean istFrei() {
        return istParkplatzFrei;
    }

    public String getKfzKennzeichen() {
        return kfzKennzeichen;
    }

    public void setKfzKennzeichen(String kfzKennzeichen) {
        this.kfzKennzeichen = kfzKennzeichen;
    }

    public void freigeben(){
        istParkplatzFrei = true;
        setKfzKennzeichen("");
    }

    public void belegen(Fahrzeug fahrzeug){
        setKfzKennzeichen(fahrzeug.getKfzKennzeichen());
        istParkplatzFrei = false;
    }
}
