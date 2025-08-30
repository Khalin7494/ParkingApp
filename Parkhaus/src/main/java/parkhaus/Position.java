package parkhaus;

public class Position {

    private final String etageNummer;
    private final int parkplatzNummer ;

    public Position(String etageNummer, int parkplatzNummer) {
        this.etageNummer = etageNummer;
        this.parkplatzNummer = parkplatzNummer;
    }

    public String getEtageNummer() {
        return etageNummer;
    }

    public int getParkplatzNummer() {
        return parkplatzNummer;
    }
}
