import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import parkhaus.Etage;
import parkhaus.Fahrzeug;
import parkhaus.Parkplatz;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Etage-Klasse Tests")
class EtageTest {

    private Etage etage;

    @BeforeEach
    void setUp() {
        // Diese Liste dient nur zur Initialisierung.
        List<Parkplatz> initialParkplaetze = new ArrayList<>();
        initialParkplaetze.add(new Parkplatz(1));
        initialParkplaetze.add(new Parkplatz(2));
        initialParkplaetze.add(new Parkplatz(3));

        // Das Etage-Objekt wird mit einer KOPIE der Liste erstellt.
        etage = new Etage("EG", initialParkplaetze);
    }

    @Test
    @DisplayName("Konstruktor sollte Etage korrekt initialisieren")
    void konstruktorSollteKorrektInitialisieren() {
        assertEquals("EG", etage.getEtageNummer(), "Die Etagennummer sollte korrekt gesetzt sein.");
        assertEquals(3, etage.getParkplaetze().size(), "Die Anzahl der Parkplätze sollte korrekt sein.");
    }

    @Test
    @DisplayName("getParkplaetze sollte eine defensive Kopie zurückgeben")
    void getParkplaetzeSollteDefensiveKopieZurueckgeben() {
        // Act: Holen Sie sich die Liste der Parkplätze von der Etage
        List<Parkplatz> erhalteneListe = etage.getParkplaetze();

        // Ändern Sie die erhaltene Liste
        erhalteneListe.remove(0);

        // Assert: Die interne Liste der Etage sollte unverändert bleiben
        assertEquals(3, etage.getParkplaetze().size(), "Die Änderung der zurückgegebenen Liste darf die interne Liste nicht beeinflussen.");
        assertNotSame(etage.getParkplaetze(), erhalteneListe, "Die zurückgegebene Liste sollte nicht dieselbe Instanz sein.");
    }

    @Test
    @DisplayName("Sollte die korrekte Anzahl freier Parkplätze zurückgeben")
    void getFreieParkplaetzeSollteKorrekteAnzahlZurueckgeben() {
        // Arrange: Zu Beginn sind alle 3 Plätze frei
        assertEquals(3, etage.getFreieParkplaetze(), "Anfänglich sollten alle Plätze frei sein.");

        // Act: Einen Parkplatz belegen. Wir holen den Parkplatz direkt von der Etage.
        Parkplatz zuBelegenderPlatz = etage.getParkplaetze().get(0);
        zuBelegenderPlatz.belegen(new Fahrzeug("TEST-1"));

        // Assert: Die Anzahl der freien Plätze sollte sinken.
        assertEquals(2, etage.getFreieParkplaetze(), "Nach dem Belegen eines Platzes sollte die Anzahl der freien Plätze sinken.");
    }

    @Test
    @DisplayName("Sollte einen freien Platz finden, wenn einer existiert")
    void findeFreienParkplatzSollteEinenFreienPlatzFinden() {
        // Act
        Parkplatz freierPlatz = etage.findeFreienParkplatz();

        // Assert
        assertNotNull(freierPlatz, "Ein freier Parkplatz sollte gefunden werden.");
        assertTrue(freierPlatz.istFrei(), "Der gefundene Platz sollte frei sein.");
        assertEquals(1, freierPlatz.getPlatzNummer(), "Es sollte der erste verfügbare Parkplatz (mit Nummer 1) gefunden werden.");
    }

    @Test
    @DisplayName("Sollte null zurückgeben, wenn die Etage voll ist")
    void findeFreienParkplatzSollteNullZurueckgebenWennVoll() {
        // Arrange: Alle Plätze auf der Etage belegen
        for (Parkplatz p : etage.getParkplaetze()) {
            p.belegen(new Fahrzeug("FILL-" + p.getPlatzNummer()));
        }
        assertEquals(0, etage.getFreieParkplaetze(), "Sicherstellen, dass die Etage für den Test voll ist.");

        // Act
        Parkplatz freierPlatz = etage.findeFreienParkplatz();

        // Assert
        assertNull(freierPlatz, "Wenn die Etage voll ist, sollte null zurückgegeben werden.");
    }
}