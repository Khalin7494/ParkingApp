import helpers.TestDatenbankHelper;
import org.junit.jupiter.api.*;
import parkhaus.Fahrzeug;
import parkhaus.Parkhaus;
import parkhaus.Position;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Parkhaus-Klasse Integrationstests")
public class ParkhausTest {

    private Parkhaus parkhaus;

    @BeforeEach
    void setUp() {
        // Vor jedem Test wird die Datenbank bereinigt
        TestDatenbankHelper.dbReinigung();
        // Wir laden das Parkhaus, das jetzt in einem sauberen Zustand ist.
        this.parkhaus = new Parkhaus(1);
    }

    @Nested
    @DisplayName("Strukturverwaltung (Etagen und Parkplätze)")
    class StrukturverwaltungTests {

        @Test
        @DisplayName("sollte eine Etage erfolgreich hinzufügen")
        void testAddEtage() {
            assertEquals(0, parkhaus.getEtagen().size(), "Anfangs sollte es keine Etagen geben.");

            boolean erfolg = parkhaus.addEtage();

            assertTrue(erfolg, "Das Hinzufügen einer Etage sollte erfolgreich sein.");
            assertEquals(1, parkhaus.getEtagen().size(), "Die Anzahl der Etagen im Objekt sollte sich auf 1 erhöhen.");

            // Überprüfen der Persistenz durch Neuladen des Parkhauses
            Parkhaus neuGeladen = new Parkhaus(1);
            assertEquals(1, neuGeladen.getEtagen().size(), "Die neue Etage muss in der Datenbank gespeichert werden.");
        }

        @Test
        @DisplayName("sollte einen Parkplatz erfolgreich hinzufügen")
        void testAddParkplatz() {
            parkhaus.addEtage(); // Zuerst eine Etage hinzufügen
            assertEquals(0, parkhaus.getEtagen().get(0).getParkplaetze().size(), "Die neue Etage sollte anfangs keine Parkplätze haben.");

            boolean erfolg = parkhaus.addParkplatz("1");

            assertTrue(erfolg, "Das Hinzufügen eines Parkplatzes sollte erfolgreich sein.");
            assertEquals(1, parkhaus.getEtagen().get(0).getParkplaetze().size(), "Die Anzahl der Parkplätze sollte sich auf 1 erhöhen.");
        }

        @Test
        @DisplayName("sollte die letzte Etage erfolgreich entfernen")
        void testRemoveEtage() {
            parkhaus.addEtage(); // Etage 1
            parkhaus.addEtage(); // Etage 2
            assertEquals(2, parkhaus.getEtagen().size());

            boolean erfolg = parkhaus.removeEtage();

            assertTrue(erfolg, "Das Entfernen einer Etage sollte erfolgreich sein.");
            assertEquals(1, parkhaus.getEtagen().size(), "Die Anzahl der Etagen sollte auf 1 reduziert werden.");
        }

        @Test
        @DisplayName("sollte den letzten Parkplatz erfolgreich entfernen")
        void testRemoveParkplatz() {
            parkhaus.addEtage();
            parkhaus.addParkplatz("1");
            parkhaus.addParkplatz("1");
            assertEquals(2, parkhaus.getEtagen().get(0).getParkplaetze().size());

            boolean erfolg = parkhaus.removeParkplatz("1");

            assertTrue(erfolg, "Das Entfernen eines Parkplatzes sollte erfolgreich sein.");
            assertEquals(1, parkhaus.getEtagen().get(0).getParkplaetze().size(), "Die Anzahl der Parkplätze sollte auf 1 reduziert werden.");
        }
    }

    @Nested
    @DisplayName("Fahrzeugbetrieb")
    class FahrzeugbetriebTests {

        private Fahrzeug fahrzeug;

        @BeforeEach
        void fahrzeugSetup() {
            // Wir richten eine Umgebung mit einem Parkplatz für jeden Test ein
            parkhaus.addEtage();
            parkhaus.addParkplatz("1");
            this.fahrzeug = new Fahrzeug("S-KH1234");
        }

        @Test
        @DisplayName("sollte einem Fahrzeug einen Parkplatz zuweisen und den Status aktualisieren")
        void testParkplatzZuweisen() {
            assertTrue(parkhaus.hatFreienPlatz(), "Anfangs sollte ein freier Platz vorhanden sein.");
            assertEquals(1, parkhaus.getAnzahlFreierPlaetze());

            boolean erfolg = parkhaus.parkplatzZuweisen(fahrzeug);

            assertTrue(erfolg, "Die Zuweisung eines Parkplatzes sollte erfolgreich sein.");
            assertFalse(parkhaus.hatFreienPlatz(), "Nach der Zuweisung sollte kein freier Platz mehr vorhanden sein.");
            assertEquals(0, parkhaus.getAnzahlFreierPlaetze());
        }

        @Test
        @DisplayName("sollte ein Fahrzeug entfernen und den Status aktualisieren")
        void testEntferneFahrzeug() {
            parkhaus.parkplatzZuweisen(fahrzeug);
            assertFalse(parkhaus.hatFreienPlatz());

            boolean erfolg = parkhaus.entferneFahrzeug(fahrzeug);

            assertTrue(erfolg, "Das Entfernen eines Fahrzeugs sollte erfolgreich sein.");
            assertTrue(parkhaus.hatFreienPlatz(), "Nach dem Entfernen sollte wieder ein freier Platz vorhanden sein.");
        }

        @Test
        @DisplayName("sollte ein geparktes Fahrzeug finden")
        void testSucheFahrzeug_Found() {
            parkhaus.parkplatzZuweisen(fahrzeug);
            Position pos = parkhaus.sucheFahrzeug("S-KH1234");
            assertNotNull(pos, "Die Position sollte nicht null sein.");
            assertEquals("1", pos.getEtageNummer());
            assertEquals(1, pos.getParkplatzNummer());
        }

        @Test
        @DisplayName("sollte null zurückgeben, wenn das Fahrzeug nicht gefunden wird")
        void testSucheFahrzeug_NotFound() {
            Position pos = parkhaus.sucheFahrzeug("GIBTS-NICHT-FAHRZEUG");
            assertNull(pos, "Die Position sollte null sein, wenn das Fahrzeug nicht existiert.");
        }
    }
}