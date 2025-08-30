package parkhaus;

public class Administrator {

    private String name;
    private Parkhaus parkhaus;

    public Administrator(String name, Parkhaus parkhaus) {
        this.name = name;
        this.parkhaus = parkhaus;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

//    public Parkhaus erstelleNeuesParkhaus(){
//        ParkhausRepository repository = new ParkhausRepository();
//        return repository.erstelleNeuesParkhaus();
//    }

    public Position sucheFahrzeug(String kfzKennzeichen){
        return this.parkhaus.sucheFahrzeug(kfzKennzeichen);
    }

    public int zeigeFreiePlaetze(){
        return this.parkhaus.getAnzahlFreierPlaetze();
    }

    public void fuegeEtageHinzu() {
        this.parkhaus.addEtage();
    }

    public void fuegeParkplatzHinzu(String etageNummer) {
        this.parkhaus.addParkplatz(etageNummer);
    }

    public boolean entferneLetzteEtage(){
        return this.parkhaus.removeEtage();
    }

    public boolean entferneLetztenParkplatz(String etageNummer){
        return this.parkhaus.removeParkplatz(etageNummer);
    }
}
