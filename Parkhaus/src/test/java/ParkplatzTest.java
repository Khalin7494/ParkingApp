import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import parkhaus.Fahrzeug;
import parkhaus.Parkplatz;

import static org.junit.jupiter.api.Assertions.*;

class ParkplatzTest {

    private Parkplatz freierParkplatz;
    private Fahrzeug testFahrzeug;

    @BeforeEach
    void setUp() {
        // Für jeden Test erstellen wir einen „sauberen“ freien Parkplatz
        freierParkplatz = new Parkplatz(5);

        testFahrzeug = new Fahrzeug("TEST-123");
    }

    @Test
    @DisplayName("Die Methode belegen() muss den Parkplatz korrekt belegen")
    void belegenShouldOccupySpot() {
        // Arrange: wir haben freien Parkplatz (ab SetUp)
        assertTrue(freierParkplatz.istFrei(), "Zunächst muss der Parkplatz frei sein.");

        freierParkplatz.belegen(testFahrzeug);

        assertFalse(freierParkplatz.istFrei(), "Nach dem Aufruf von belegen() muss der Parkplatz belegt werden.");
        assertEquals("TEST-123", freierParkplatz.getKfzKennzeichen(), "Das Kennzeichen des Fahrzeugs muss in der Parkplatz Klasse gespeichert werden.");
    }

    @Test
    @DisplayName("Die Methode freigeben() sollte Parkplatz korrekt freigeben")
    void freigebenShouldReleaseSpot() {
        // Arrange: Nehmen wir uns zunächst etwas Platz, damit wir etwas frei machen können
        freierParkplatz.belegen(testFahrzeug);
        assertFalse(freierParkplatz.istFrei(), "Stellen wir zum Testen sicher, dass der Platz belegt ist.");

        freierParkplatz.freigeben();

        assertTrue(freierParkplatz.istFrei(), "Nach dem Aufruf von freigeben() sollte der Parkplatz frei werden.");
        assertEquals("", freierParkplatz.getKfzKennzeichen(), "Das Kennzeichen muss entfernt werden.");
    }

    @Test
    @DisplayName("Vollzyklus: Platz belegen und dann freigeben")
    void fullCycleBelegenThenFreigeben() {
        // 1. Überprüfen des Ausgangszustands
        assertTrue(freierParkplatz.istFrei());
        assertEquals("", freierParkplatz.getKfzKennzeichen());

        // 2. Besetzen
        freierParkplatz.belegen(testFahrzeug);
        assertFalse(freierParkplatz.istFrei());
        assertEquals("TEST-123", freierParkplatz.getKfzKennzeichen());

        // 3. Befreien
        freierParkplatz.freigeben();
        assertTrue(freierParkplatz.istFrei());
        assertEquals("", freierParkplatz.getKfzKennzeichen());
    }
}