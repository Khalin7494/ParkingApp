package parkhaus.datenbank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import parkhaus.Etage;
import parkhaus.Fahrzeug;
import parkhaus.Parkplatz;
import parkhaus.Position;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ParkhausRepositoryTest {

    @Mock
    private Connection conn;

    @Mock
    private PreparedStatement pstmt;

    @Mock
    private ResultSet rs;

    private ParkhausRepository repository;

    @BeforeEach
    void setUp() {
        // Initialisiere das Repository mit der Mock-Verbindung vor jedem Test
        repository = new ParkhausRepository(conn);
    }

    @Test
    void addEtage_sollteNeueEtageHinzufuegen() throws SQLException {
        // Arrange
        String countSql = "SELECT COUNT(*) FROM etage WHERE parkhaus_id = ?";
        String insertSql = "INSERT INTO etage (etagenummer, parkhaus_id) VALUES (?, ?)";

        // Mocking für die Zählabfrage
        PreparedStatement countPstmt = mock(PreparedStatement.class);
        ResultSet countRs = mock(ResultSet.class);
        when(conn.prepareStatement(countSql)).thenReturn(countPstmt);
        when(countPstmt.executeQuery()).thenReturn(countRs);
        when(countRs.next()).thenReturn(true);
        when(countRs.getInt(1)).thenReturn(2); // Angenommen, es gibt bereits 2 Etagen

        // Mocking für die Einfügeabfrage
        PreparedStatement insertPstmt = mock(PreparedStatement.class);
        when(conn.prepareStatement(insertSql)).thenReturn(insertPstmt);
        when(insertPstmt.executeUpdate()).thenReturn(1);

        // Act
        Etage neueEtage = repository.addEtage(1);

        // Assert
        assertNotNull(neueEtage);
        assertEquals("3", neueEtage.getEtageNummer()); // Die neue Etage sollte Nummer 3 haben

        // Verify
        verify(countPstmt).setInt(1, 1);
        verify(insertPstmt).setString(1, "3");
        verify(insertPstmt).setInt(2, 1);
    }

    @Test
    void entEtage_sollteLetzteEtageEntfernen() throws SQLException {
        // Arrange
        String selectMaxEtageSql = "SELECT MAX(TO_NUMBER(etagenummer)) FROM etage WHERE parkhaus_id = ?";
        String deleteParkplaetzeSql = "DELETE FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ?";
        String deleteEtageSql = "DELETE FROM etage WHERE parkhaus_id = ? AND etagenummer = ?";

        PreparedStatement selectPstmt = mock(PreparedStatement.class);
        PreparedStatement deletePlaetzePstmt = mock(PreparedStatement.class);
        PreparedStatement deleteEtagePstmt = mock(PreparedStatement.class);
        ResultSet selectRs = mock(ResultSet.class);

        when(conn.prepareStatement(selectMaxEtageSql)).thenReturn(selectPstmt);
        when(selectPstmt.executeQuery()).thenReturn(selectRs);
        when(selectRs.next()).thenReturn(true);
        when(selectRs.getString(1)).thenReturn("5"); // Die höchste Etage ist 5

        when(conn.prepareStatement(deleteParkplaetzeSql)).thenReturn(deletePlaetzePstmt);
        when(conn.prepareStatement(deleteEtageSql)).thenReturn(deleteEtagePstmt);

        // Act
        boolean result = repository.entEtage(1);

        // Assert
        assertTrue(result);

        // Verify transaction handling
        verify(conn).setAutoCommit(false);
        verify(conn).commit();
        verify(conn).setAutoCommit(true);
        verify(conn, never()).rollback();

        // Verify SQL execution
        verify(selectPstmt).setInt(1, 1);
        verify(deletePlaetzePstmt).setInt(1, 1);
        verify(deletePlaetzePstmt).setString(2, "5");
        verify(deletePlaetzePstmt).executeUpdate();
        verify(deleteEtagePstmt).setInt(1, 1);
        verify(deleteEtagePstmt).setString(2, "5");
        verify(deleteEtagePstmt).executeUpdate();
    }

    @Test
    void entEtage_sollteBeiFehlerRollbackDurchfuehren() throws SQLException {
        // Arrange
        reset(conn); // reset mock from setup
        String selectMaxEtageSql = "SELECT MAX(TO_NUMBER(etagenummer)) FROM etage WHERE parkhaus_id = ?";
        PreparedStatement selectPstmt = mock(PreparedStatement.class);
        ResultSet selectRs = mock(ResultSet.class);
        when(conn.prepareStatement(selectMaxEtageSql)).thenReturn(selectPstmt);
        when(selectPstmt.executeQuery()).thenReturn(selectRs);
        when(selectRs.next()).thenReturn(true);
        when(selectRs.getString(1)).thenReturn("5");

        // Simulate failure on deleting parkplätze
        when(conn.prepareStatement("DELETE FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ?"))
                .thenThrow(new SQLException("Fehler beim Löschen der Parkplätze"));

        // Act
        boolean result = repository.entEtage(1);

        // Assert
        assertFalse(result);

        // Verify transaction handling
        verify(conn).setAutoCommit(false);
        verify(conn).rollback();
        verify(conn).setAutoCommit(true);
        verify(conn, never()).commit();
    }

    @Test
    void addParkplatz_sollteNeuenParkplatzHinzufuegen() throws SQLException {
        // Arrange
        String countSql = "SELECT COUNT(*) FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ?";
        String insertSql = "INSERT INTO parkplatz (platznummer, etage_nummer, parkhaus_id, ist_parkplatz_frei) " +
                "VALUES (?, ?, ?, 1)";

        PreparedStatement countPstmt = mock(PreparedStatement.class);
        ResultSet countRs = mock(ResultSet.class);
        when(conn.prepareStatement(countSql)).thenReturn(countPstmt);
        when(countPstmt.executeQuery()).thenReturn(countRs);
        when(countRs.next()).thenReturn(true);
        when(countRs.getInt(1)).thenReturn(10); // 10 Parkplätze existieren bereits

        PreparedStatement insertPstmt = mock(PreparedStatement.class);
        when(conn.prepareStatement(insertSql)).thenReturn(insertPstmt);
        when(insertPstmt.executeUpdate()).thenReturn(1);

        // Act
        Parkplatz neuerParkplatz = repository.addParkplatz(1, "EG");

        // Assert
        assertNotNull(neuerParkplatz);
        assertEquals(11, neuerParkplatz.getPlatzNummer());

        // Verify
        verify(countPstmt).setInt(1, 1);
        verify(countPstmt).setString(2, "EG");
        verify(insertPstmt).setInt(1, 11);
        verify(insertPstmt).setString(2, "EG");
        verify(insertPstmt).setInt(3, 1);
    }

    @Test
    void sucheFahrzeug_solltePositionZurueckgebenWennGefunden() throws SQLException {
        // Arrange
        String sql = "SELECT etage_nummer, platznummer FROM parkplatz WHERE kfz_kennzeichen = ? AND parkhaus_id = ?";
        when(conn.prepareStatement(sql)).thenReturn(pstmt);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("etage_nummer")).thenReturn("2");
        when(rs.getInt("platznummer")).thenReturn(42);

        // Act
        Position position = repository.sucheFahrzeug("B-XY-123", 1);

        // Assert
        assertNotNull(position);
        assertEquals("2", position.getEtageNummer());
        assertEquals(42, position.getParkplatzNummer());

        // Verify
        verify(pstmt).setString(1, "B-XY-123");
        verify(pstmt).setInt(2, 1);
    }

    @Test
    void sucheFahrzeug_sollteNullZurueckgebenWennNichtGefunden() throws SQLException {
        // Arrange
        String sql = "SELECT etage_nummer, platznummer FROM parkplatz WHERE kfz_kennzeichen = ? AND parkhaus_id = ?";
        when(conn.prepareStatement(sql)).thenReturn(pstmt);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false); // Fahrzeug nicht gefunden

        // Act
        Position position = repository.sucheFahrzeug("B-XX-999", 1);

        // Assert
        assertNull(position);

        // Verify
        verify(pstmt).setString(1, "B-XX-999");
        verify(pstmt).setInt(2, 1);
    }

    @Test
    void entParkplatz_sollteLetztenParkplatzEntfernen() throws SQLException {
        // Arrange
        String sql = "DELETE FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ? AND platznummer = " +
                "(SELECT MAX(platznummer) FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ?)";
        when(conn.prepareStatement(sql)).thenReturn(pstmt);
        when(pstmt.executeUpdate()).thenReturn(1); // 1 row affected

        // Act
        boolean result = repository.entParkplatz(1, "EG");

        // Assert
        assertTrue(result);

        // Verify
        verify(pstmt).setInt(1, 1);
        verify(pstmt).setString(2, "EG");
        verify(pstmt).setInt(3, 1);
        verify(pstmt).setString(4, "EG");
    }

    @Test
    void getAnzahlFreierPlaetze_sollteKorrekteAnzahlZurueckgeben() throws SQLException {
        // Arrange
        String sql = "SELECT COUNT(*) FROM parkplatz WHERE ist_parkplatz_frei = 1 AND parkhaus_id = ?";
        when(conn.prepareStatement(sql)).thenReturn(pstmt);
        when(pstmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getInt(1)).thenReturn(50);

        // Act
        int anzahl = repository.getAnzahlFreierPlaetze(1);

        // Assert
        assertEquals(50, anzahl);

        // Verify
        verify(pstmt).setInt(1, 1);
    }

    @Test
    void entferneFahrzeug_sollteFahrzeugEntfernen() throws SQLException {
        // Arrange
        String sql = "UPDATE parkplatz SET ist_parkplatz_frei = 1, kfz_kennzeichen = NULL " +
                "WHERE kfz_kennzeichen = ? AND parkhaus_id = ?";
        when(conn.prepareStatement(sql)).thenReturn(pstmt);
        when(pstmt.executeUpdate()).thenReturn(1);
        Fahrzeug fahrzeug = new Fahrzeug("B-XY-123");

        // Act
        boolean result = repository.entferneFahrzeug(fahrzeug, 1);

        // Assert
        assertTrue(result);

        // Verify
        verify(pstmt).setString(1, "B-XY-123");
        verify(pstmt).setInt(2, 1);
    }

    @Test
    void ladeEtagenFuerParkhaus_sollteEtagenMitParkplaetzenLaden() throws SQLException {
        // Arrange
        String etagenSql = "SELECT etagenummer FROM etage WHERE parkhaus_id = ? ORDER BY TO_NUMBER(etagenummer)";
        String parkplatzSql = "SELECT platznummer, ist_parkplatz_frei, kfz_kennzeichen " +
                "FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ? ORDER BY platznummer";

        PreparedStatement etagenPstmt = mock(PreparedStatement.class);
        ResultSet etagenRs = mock(ResultSet.class);
        PreparedStatement parkplatzPstmt = mock(PreparedStatement.class);
        ResultSet parkplatzRs = mock(ResultSet.class);

        when(conn.prepareStatement(etagenSql)).thenReturn(etagenPstmt);
        when(etagenPstmt.executeQuery()).thenReturn(etagenRs);

        // Simulate finding one etage: "1"
        when(etagenRs.next()).thenReturn(true).thenReturn(false);
        when(etagenRs.getString("etagenummer")).thenReturn("1");

        // Mock the call for parkplätze for etage "1"
        when(conn.prepareStatement(parkplatzSql)).thenReturn(parkplatzPstmt);
        when(parkplatzPstmt.executeQuery()).thenReturn(parkplatzRs);

        // Simulate finding two parkplätze on etage "1"
        when(parkplatzRs.next()).thenReturn(true).thenReturn(true).thenReturn(false);
        // First parkplatz: occupied
        when(parkplatzRs.getInt("platznummer")).thenReturn(101).thenReturn(102);
        when(parkplatzRs.getInt("ist_parkplatz_frei")).thenReturn(0).thenReturn(1);
        when(parkplatzRs.getString("kfz_kennzeichen")).thenReturn("B-OS-101").thenReturn(null);

        // Act
        java.util.List<Etage> etagen = repository.ladeEtagenFuerParkhaus(1);

        // Assert
        assertNotNull(etagen);
        assertEquals(1, etagen.size());

        Etage ersteEtage = etagen.get(0);
        assertEquals("1", ersteEtage.getEtageNummer());
        assertEquals(2, ersteEtage.getParkplaetze().size());

        Parkplatz p1 = ersteEtage.getParkplaetze().get(0);
        assertEquals(101, p1.getPlatzNummer());
        assertFalse(p1.istFrei());
        assertEquals("B-OS-101", p1.getKfzKennzeichen()); // Dies ist korrekt für belegte Plätze

        Parkplatz p2 = ersteEtage.getParkplaetze().get(1);
        assertEquals(102, p2.getPlatzNummer());
        assertTrue(p2.istFrei());
        assertEquals("", p2.getKfzKennzeichen()); // Geändert von assertNull auf assertEquals("")

        // Verify
        verify(etagenPstmt).setInt(1, 1);
        verify(parkplatzPstmt).setInt(1, 1);
        verify(parkplatzPstmt).setString(2, "1");
    }

    @Test
    void parkplatzZuweisen_sollteBeiErfolgTrueZurueckgeben() throws SQLException {
        // Arrange
        String mergeSql = "MERGE INTO fahrzeug f " +
                "USING (SELECT ? AS kfz_kennzeichen FROM dual) new_f " +
                "ON (f.kfz_kennzeichen = new_f.kfz_kennzeichen) " +
                "WHEN NOT MATCHED THEN INSERT (kfz_kennzeichen) VALUES (new_f.kfz_kennzeichen)";
        String selectForUpdateSql = "SELECT etage_nummer, platznummer FROM parkplatz " +
                "WHERE ist_parkplatz_frei = 1 AND parkhaus_id = ? AND ROWNUM = 1 FOR UPDATE";
        String updateSql = "UPDATE parkplatz SET ist_parkplatz_frei = 0, kfz_kennzeichen = ? " +
                "WHERE platznummer = ? AND etage_nummer = ? AND parkhaus_id = ?";

        PreparedStatement mergePstmt = mock(PreparedStatement.class);
        PreparedStatement selectPstmt = mock(PreparedStatement.class);
        PreparedStatement updatePstmt = mock(PreparedStatement.class);
        ResultSet selectRs = mock(ResultSet.class);

        when(conn.prepareStatement(mergeSql)).thenReturn(mergePstmt);
        when(conn.prepareStatement(selectForUpdateSql)).thenReturn(selectPstmt);
        when(conn.prepareStatement(updateSql)).thenReturn(updatePstmt);

        when(selectPstmt.executeQuery()).thenReturn(selectRs);
        when(selectRs.next()).thenReturn(true);
        when(selectRs.getString("etage_nummer")).thenReturn("3");
        when(selectRs.getInt("platznummer")).thenReturn(15);

        Fahrzeug fahrzeug = new Fahrzeug("B-NEW-CAR");

        // Act
        boolean result = repository.parkplatzZuweisen(fahrzeug, 1);

        // Assert
        assertTrue(result);

        // Verify transaction
        verify(conn).setAutoCommit(false);
        verify(conn).commit();
        verify(conn, never()).rollback();
        verify(conn).setAutoCommit(true);

        // Verify SQL calls
        verify(mergePstmt).setString(1, "B-NEW-CAR");
        verify(mergePstmt).executeUpdate();

        verify(selectPstmt).setInt(1, 1);
        verify(selectPstmt).executeQuery();

        verify(updatePstmt).setString(1, "B-NEW-CAR");
        verify(updatePstmt).setInt(2, 15);
        verify(updatePstmt).setString(3, "3");
        verify(updatePstmt).setInt(4, 1);
        verify(updatePstmt).executeUpdate();
    }

    @Test
    void parkplatzZuweisen_sollteBeiKeinemFreienPlatzFalseZurueckgeben() throws SQLException {
        // Arrange
        String mergeSql = "MERGE INTO fahrzeug f " +
                "USING (SELECT ? AS kfz_kennzeichen FROM dual) new_f " +
                "ON (f.kfz_kennzeichen = new_f.kfz_kennzeichen) " +
                "WHEN NOT MATCHED THEN INSERT (kfz_kennzeichen) VALUES (new_f.kfz_kennzeichen)";
        String selectForUpdateSql = "SELECT etage_nummer, platznummer FROM parkplatz " +
                "WHERE ist_parkplatz_frei = 1 AND parkhaus_id = ? AND ROWNUM = 1 FOR UPDATE";

        PreparedStatement mergePstmt = mock(PreparedStatement.class);
        PreparedStatement selectPstmt = mock(PreparedStatement.class);
        ResultSet selectRs = mock(ResultSet.class);

        when(conn.prepareStatement(mergeSql)).thenReturn(mergePstmt);
        when(conn.prepareStatement(selectForUpdateSql)).thenReturn(selectPstmt);

        when(selectPstmt.executeQuery()).thenReturn(selectRs);
        when(selectRs.next()).thenReturn(false); // Kein freier Platz gefunden

        Fahrzeug fahrzeug = new Fahrzeug("B-NO-SPOT");

        // Act
        boolean result = repository.parkplatzZuweisen(fahrzeug, 1);

        // Assert
        assertFalse(result);

        // Verify transaction
        verify(conn).setAutoCommit(false);
        verify(conn).rollback(); // Rollback muss aufgerufen werden
        verify(conn, never()).commit();
        verify(conn).setAutoCommit(true);

        // Verify, dass die Update-Anweisung nie vorbereitet wurde
        verify(conn, never()).prepareStatement(contains("UPDATE parkplatz"));
    }

    @Test
    void parkplatzZuweisen_sollteBeiSqlFehlerRollbackDurchfuehren() throws SQLException {
        // Arrange
        String mergeSql = "MERGE INTO fahrzeug f " +
                "USING (SELECT ? AS kfz_kennzeichen FROM dual) new_f " +
                "ON (f.kfz_kennzeichen = new_f.kfz_kennzeichen) " +
                "WHEN NOT MATCHED THEN INSERT (kfz_kennzeichen) VALUES (new_f.kfz_kennzeichen)";

        // Simuliere einen Fehler bei der ersten DB-Operation
        when(conn.prepareStatement(mergeSql))
                .thenThrow(new SQLException("DB Fehler beim MERGE"));

        Fahrzeug fahrzeug = new Fahrzeug("B-FAIL-SQL");

        // Act
        boolean result = repository.parkplatzZuweisen(fahrzeug, 1);

        // Assert
        assertFalse(result);

        // Verify transaction
        verify(conn).setAutoCommit(false);
        verify(conn).rollback(); // Rollback muss bei einem Fehler aufgerufen werden
        verify(conn, never()).commit();
        verify(conn).setAutoCommit(true);
    }
}