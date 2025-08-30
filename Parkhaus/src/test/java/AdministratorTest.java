import helpers.TestDatenbankHelper;
import org.junit.jupiter.api.*;
import parkhaus.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Administrator-Funktionalitätstests")
class AdministratorTest {

    private Parkhaus parkhaus;
    private Administrator admin;

    @BeforeEach
    void setUp() {
        // Vor jedem Test wird die Datenbank bereinigt und mit einem leeren Parkhaus initialisiert.
        TestDatenbankHelper.dbReinigung();
        this.parkhaus = new Parkhaus(1); 
        this.admin = new Administrator("Test-Admin", this.parkhaus);
    }

    @Nested
    @DisplayName("Etagen- und Parkplatzverwaltung")
    class ManagementTests {

        @Test
        @DisplayName("Sollte eine Etage hinzufügen und die Anzahl korrekt aktualisieren")
        void fuegeEtageHinzu() {
            assertEquals(0, parkhaus.getEtagen().size(), "Das Parkhaus sollte anfangs keine Etagen haben.");

            admin.fuegeEtageHinzu();

            assertEquals(1, parkhaus.getEtagen().size(), "Die Anzahl der Etagen im Objekt sollte 1 sein.");

            // Überprüfen der Persistenz durch Neuladen
            Parkhaus neuGeladen = new Parkhaus(1);
            assertEquals(1, neuGeladen.getEtagen().size(), "Die neue Etage muss in der Datenbank gespeichert werden.");
        }

        @Test
        @DisplayName("Sollte die letzte Etage entfernen")
        void entferneLetzteEtage() {
            admin.fuegeEtageHinzu(); // Etage 1
            admin.fuegeEtageHinzu(); // Etage 2
            assertEquals(2, parkhaus.getEtagen().size());

            admin.entferneLetzteEtage();

            assertEquals(1, parkhaus.getEtagen().size(), "Die Anzahl der Etagen im Objekt sollte auf 1 reduziert werden.");
            assertEquals("1", parkhaus.getEtagen().get(0).getEtageNummer(), "Die verbleibende Etage sollte die Nummer 1 haben.");
        }

        @Test
        @DisplayName("Sollte einen Parkplatz zu einer bestimmten Etage hinzufügen")
        void fuegeParkplatzHinzu() {
            admin.fuegeEtageHinzu(); // Etage 1
            assertEquals(0, parkhaus.getEtagen().get(0).getParkplaetze().size(), "Die neue Etage sollte keine Parkplätze haben.");

            admin.fuegeParkplatzHinzu("1");

            assertEquals(1, parkhaus.getEtagen().get(0).getParkplaetze().size(), "Die Anzahl der Parkplätze sollte 1 sein.");
        }

        @Test
        @DisplayName("Sollte den letzten Parkplatz von einer bestimmten Etage entfernen")
        void entferneLetztenParkplatz() {
            admin.fuegeEtageHinzu(); // Etage 1
            admin.fuegeParkplatzHinzu("1");
            admin.fuegeParkplatzHinzu("1");
            assertEquals(2, parkhaus.getEtagen().get(0).getParkplaetze().size());

            admin.entferneLetztenParkplatz("1");

            assertEquals(1, parkhaus.getEtagen().get(0).getParkplaetze().size(), "Die Anzahl der Parkplätze sollte auf 1 reduziert werden.");
        }
    }

    @Nested
    @DisplayName("Fahrzeugverwaltung")
    class VehicleTests {
        private Fahrzeug fahrzeug;

        @BeforeEach
        void vehicleSetup() {
            this.fahrzeug = new Fahrzeug("TEST-AUTO-1");
            // Richten eine Etage und einen Parkplatz für die Tests ein
            admin.fuegeEtageHinzu();
            admin.fuegeParkplatzHinzu("1");
        }

        @Test
        @DisplayName("Sollte die Anzahl der freien Plätze korrekt anzeigen")
        void zeigeFreiePlaetze() {
            assertEquals(1, admin.zeigeFreiePlaetze(), "Es sollte 1 freier Platz vorhanden sein.");
            parkhaus.parkplatzZuweisen(fahrzeug);
            assertEquals(0, admin.zeigeFreiePlaetze(), "Es sollten keine freien Plätze mehr vorhanden sein.");
            parkhaus.entferneFahrzeug(fahrzeug);
            assertEquals(1, admin.zeigeFreiePlaetze(), "Es sollte wieder 1 freier Platz vorhanden sein.");
        }

        @Test
        @DisplayName("Sollte ein geparktes Fahrzeug finden")
        void sucheFahrzeug_Found() {
            parkhaus.parkplatzZuweisen(fahrzeug);
            Position pos = admin.sucheFahrzeug("TEST-AUTO-1");
            assertNotNull(pos, "Die Position sollte nicht null sein.");
            assertEquals("1", pos.getEtageNummer());
            assertEquals(1, pos.getParkplatzNummer());
        }

        @Test
        @DisplayName("Sollte null zurückgeben, wenn das Fahrzeug nicht gefunden wird")
        void sucheFahrzeug_NotFound() {
            Position pos = admin.sucheFahrzeug("GIBTS-NICHT-404");
            assertNull(pos, "Die Position sollte null sein, wenn das Fahrzeug nicht existiert.");
        }
    }
}