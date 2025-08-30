package parkhaus;

public class Fahrzeug {

    private final String kfzKennzeichen ;

    public Fahrzeug(String kfzKennzeichen ) {
        this.kfzKennzeichen  = kfzKennzeichen ;
    }

    public String getKfzKennzeichen() {
        return kfzKennzeichen ;
    }
}
