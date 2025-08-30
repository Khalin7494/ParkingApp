package parkhaus.datenbank;

import parkhaus.*;
import parkhaus.DatabaseHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ParkhausRepository {

    private final Connection conn;

    public ParkhausRepository() {
        try {
            // Beim Erstellen eines Repositorys erhalten wir eine einzelne, bereits geöffnete Verbindung.
            this.conn = DatabaseHelper.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Fehler beim Verbinden mit der Datenbank.", e);
        }
    }

    // Konstruktor für Testzwecke, um eine Mock-Verbindung zu injizieren
    public ParkhausRepository(Connection conn) {
        this.conn = conn;
    }

//    public Parkhaus erstelleNeuesParkhaus() {
//        String sql = "INSERT INTO parkhaus (parkhaus_id) VALUES (parkhaus_id_seq.NEXTVAL)";
//        String[] returnId = {"parkhaus_id"};
//
//        try (PreparedStatement pstmt = this.conn.prepareStatement(sql, returnId)) {
//
//            int affectedRows = pstmt.executeUpdate();
//
//            if (affectedRows > 0) {
//                try (ResultSet rs = pstmt.getGeneratedKeys()) {
//                    if (rs.next()) {
//                        int neueId = rs.getInt(1);
//                        return new Parkhaus(neueId);
//                    }
//                }
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return null;
//    }

    public Etage addEtage(int parkhausId) {
        String countEtagen = "SELECT COUNT(*) FROM etage WHERE parkhaus_id = ?";
        String neueEtageNummer;

        try (PreparedStatement countPstmt = this.conn.prepareStatement(countEtagen)){
            countPstmt.setInt(1, parkhausId);
            ResultSet rs = countPstmt.executeQuery();
            neueEtageNummer = rs.next() ? String.valueOf(rs.getInt(1) + 1) : "1";

            String insertSql = "INSERT INTO etage (etagenummer, parkhaus_id) VALUES (?, ?)";
            try (PreparedStatement insertPstmt = this.conn.prepareStatement(insertSql)) {
                insertPstmt.setString(1, neueEtageNummer);
                insertPstmt.setInt(2, parkhausId);
                if (insertPstmt.executeUpdate() > 0){
                    return new Etage(neueEtageNummer, new ArrayList<>());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean entEtage(int parkhausId){
        String selectEtageSql = "SELECT MAX(TO_NUMBER(etagenummer)) FROM etage WHERE parkhaus_id = ?";
        String etageToDelete = null;

        try (PreparedStatement selectPstmt = this.conn.prepareStatement(selectEtageSql)){
            selectPstmt.setInt(1, parkhausId);
            try (ResultSet rs = selectPstmt.executeQuery()) {
                if (rs.next()) {
                    etageToDelete = rs.getString(1);
                }
            }
        } catch (SQLException e){
            // e.printStackTrace(); // Für saubere Testausgaben entfernt
            return false;
        }

        if (etageToDelete == null) {
            return false; // Keine Etagen zum Löschen
        }

        // Wir starten eine Transaktion
        try {
            this.conn.setAutoCommit(false);

            String deleteParkplaetzeSql = "DELETE FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ?";
            try (PreparedStatement deletePlaetzePstmt = this.conn.prepareStatement(deleteParkplaetzeSql)){
                deletePlaetzePstmt.setInt(1, parkhausId);
                deletePlaetzePstmt.setString(2, etageToDelete);
                deletePlaetzePstmt.executeUpdate();
            }

            String deleteEtageSql = "DELETE FROM etage WHERE parkhaus_id = ? AND etagenummer = ?";
            try (PreparedStatement deleteEtagePstmt = this.conn.prepareStatement(deleteEtageSql)){
                deleteEtagePstmt.setInt(1, parkhausId);
                deleteEtagePstmt.setString(2, etageToDelete);
                deleteEtagePstmt.executeUpdate();
            }

            this.conn.commit(); // Wenn alles gut geht, bestätige ich die Transaktion
            return true;
        } catch (SQLException e) {
            try {
                this.conn.rollback(); // Wenn ein Fehler, mache ich die Transaktion rückgängig
            } catch (SQLException rollbackEx) {
                // rollbackEx.printStackTrace(); // Für saubere Testausgaben entfernt
            }
            // e.printStackTrace(); // Für saubere Testausgaben entfernt
            return false;
        } finally {
            try {
                this.conn.setAutoCommit(true);
            } catch (SQLException finalEx) {
                // finalEx.printStackTrace();
            }
        }
    }

    public Parkplatz addParkplatz(int parkhausId, String etageNummer) {
        String countSql = "SELECT COUNT(*) FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ?";
        int neuePlatzNummer;

        try (PreparedStatement countPstmt = this.conn.prepareStatement(countSql)) {
            // Wir ermitteln die Nummer für den neuen Parkplatz.
            countPstmt.setInt(1, parkhausId);
            countPstmt.setString(2, etageNummer);
            ResultSet rs = countPstmt.executeQuery();
            neuePlatzNummer = rs.next() ? rs.getInt(1) + 1 : 1;


            // Hinzufügen eines neuen Parkplatzes zur Datenbank.
            String insertSql = "INSERT INTO parkplatz (platznummer, etage_nummer, parkhaus_id, ist_parkplatz_frei) " +
                    "VALUES (?, ?, ?, 1)";
            try (PreparedStatement insertPstmt = this.conn.prepareStatement(insertSql)) {
                insertPstmt.setInt(1, neuePlatzNummer);
                insertPstmt.setString(2, etageNummer);
                insertPstmt.setInt(3, parkhausId);
                if (insertPstmt.executeUpdate() > 0) {
                    return new Parkplatz(neuePlatzNummer);
                }
            }
        } catch (SQLException e) {
            // e.printStackTrace();
        }
        return null;
    }

    public boolean entParkplatz(int parkhausId, String etageNummer){
        String sql = "DELETE FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ? AND platznummer = " +
                "(SELECT MAX(platznummer) FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ?)";
        try (PreparedStatement pstmt = this.conn.prepareStatement(sql)){
            pstmt.setInt(1, parkhausId);
            pstmt.setString(2, etageNummer);
            pstmt.setInt(3, parkhausId);
            pstmt.setString(4, etageNummer);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            // e.printStackTrace();
            return false;
        }
    }

    public List<Etage> ladeEtagenFuerParkhaus(int parkhausId) throws SQLException {
        List<Etage> geladeneEtage = new ArrayList<>();
        String etagenSql = "SELECT etagenummer FROM etage WHERE parkhaus_id = ? ORDER BY TO_NUMBER(etagenummer)";
        // ORDER BY TO_NUMBER(...) sorgt für die richtige Sortierung

        try (PreparedStatement etagenPstmt = this.conn.prepareStatement(etagenSql)){
            etagenPstmt.setInt(1, parkhausId);
            ResultSet etagenRs = etagenPstmt.executeQuery();

            // Für jede gefundene Etage laden wir die zugehörigen Parkplätze
            while (etagenRs.next()){
                String etageNummer = etagenRs.getString("etagenummer");
                List<Parkplatz> parkplaetze = ladeParkplaetzeFuerEtage(this.conn, parkhausId, etageNummer);
                geladeneEtage.add(new Etage(etageNummer, parkplaetze));
            }
        } catch (SQLException e){
            // System.err.println("Fehler beim Laden der Etagen: " + e.getMessage());
            // e.printStackTrace();
        }
        return geladeneEtage;
    }

    private List<Parkplatz> ladeParkplaetzeFuerEtage(Connection conn, int parkhausId, String etageNummer) throws SQLException {
        List<Parkplatz> parkplaetze = new ArrayList<>();
        String sql = "SELECT platznummer, ist_parkplatz_frei, kfz_kennzeichen " +
                "FROM parkplatz WHERE parkhaus_id = ? AND etage_nummer = ? ORDER BY platznummer";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, parkhausId);
            pstmt.setString(2, etageNummer);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()){
                int platzNummer = rs.getInt("platznummer");
                boolean istFrei = rs.getInt("ist_parkplatz_frei") == 1;
                String kfz = rs.getString("kfz_kennzeichen");

                Parkplatz parkplatz = new Parkplatz(platzNummer);
                if(!istFrei && kfz != null) {
                    parkplatz.belegen(new Fahrzeug(kfz));
                }
                parkplaetze.add(parkplatz);
            }
        }
        return parkplaetze;
    }

    public int getAnzahlFreierPlaetze(int parkhausId){
        String sql = "SELECT COUNT(*) FROM parkplatz WHERE ist_parkplatz_frei = 1 AND parkhaus_id = ?";
        try (PreparedStatement pstmt = this.conn.prepareStatement(sql)) {
            pstmt.setInt(1, parkhausId);
            ResultSet rs = pstmt.executeQuery();
            if(rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            // e.printStackTrace();
        }
        return 0;
    }

    public Position sucheFahrzeug(String kfzKennzeichen, int parkhausId){
        String sql = "SELECT etage_nummer, platznummer FROM parkplatz WHERE kfz_kennzeichen = ? AND parkhaus_id = ?";
        try (PreparedStatement pstmt = this.conn.prepareStatement(sql)){
            pstmt.setString(1, kfzKennzeichen);
            pstmt.setInt(2, parkhausId);
            ResultSet rs = pstmt.executeQuery();
            if(rs.next()){
                return new Position(rs.getString("etage_nummer"), rs.getInt("platznummer"));
            }
        } catch (SQLException e){
            // e.printStackTrace();
        }
        return null;
    }

    public boolean entferneFahrzeug(Fahrzeug fahrzeug, int parkhausId){
        String sql = "UPDATE parkplatz SET ist_parkplatz_frei = 1, kfz_kennzeichen = NULL " +
                "WHERE kfz_kennzeichen = ? AND parkhaus_id = ?";
        try (PreparedStatement pstmt = this.conn.prepareStatement(sql)){
            pstmt.setString(1, fahrzeug.getKfzKennzeichen());
            pstmt.setInt(2, parkhausId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e){
            // e.printStackTrace();
        }
        return false;
    }

    public boolean parkplatzZuweisen(Fahrzeug fahrzeug, int parkhausId){
        String sucheFreienParkplatz = "SELECT etage_nummer, platznummer FROM parkplatz " +
                "WHERE ist_parkplatz_frei = 1 AND parkhaus_id = ? AND ROWNUM = 1 FOR UPDATE";
        // SELECT ... FOR UPDATE - Zeilesperre zum Erfassen von freiem Parkplatz und Verhindern von Thread-Rennen.

        String updateParkplatz = "UPDATE parkplatz SET ist_parkplatz_frei = 0, kfz_kennzeichen = ? " +
                "WHERE platznummer = ? AND etage_nummer = ? AND parkhaus_id = ?";

        String mergeFahrzeugSql = "MERGE INTO fahrzeug f " +
                "USING (SELECT ? AS kfz_kennzeichen FROM dual) new_f " +
                "ON (f.kfz_kennzeichen = new_f.kfz_kennzeichen) " +
                "WHEN NOT MATCHED THEN INSERT (kfz_kennzeichen) VALUES (new_f.kfz_kennzeichen)";

        try {
            // Beginn der Transaktion
            this.conn.setAutoCommit(false);

            // Wir fügen das Auto zur Fahrzeugtabelle hinzu, wenn es dort nicht vorhanden ist. (UPSERT mithilfe MERGE )
            try (PreparedStatement mergePstmt = this.conn.prepareStatement(mergeFahrzeugSql)){
                mergePstmt.setString(1, fahrzeug.getKfzKennzeichen());
                mergePstmt.executeUpdate();
            }

            // Wir finden und blockieren den ersten freien Parkplatz.
            try (PreparedStatement freiPstmt = this.conn.prepareStatement(sucheFreienParkplatz)) {
                freiPstmt.setInt(1, parkhausId);
                ResultSet rs = freiPstmt.executeQuery();

                if (rs.next()) {
                    int platzNummer = rs.getInt("platznummer");
                    String etageNummer = rs.getString("etage_nummer");

                    //Wir nehmen diesen freien Parkplatz in Anspruch.
                    try (PreparedStatement updatePstmt = this.conn.prepareStatement(updateParkplatz)) {
                        updatePstmt.setString(1, fahrzeug.getKfzKennzeichen());
                        updatePstmt.setInt(2, platzNummer);
                        updatePstmt.setString(3, etageNummer);
                        updatePstmt.setInt(4, parkhausId);

                        updatePstmt.executeUpdate();
                    }
                    // Wenn alles erfolgreich ist, bestätigen wir die Transaktion.
                    this.conn.commit();
                    return true;

                } else {
                    // Es sind keine freien Parkplätze vorhanden. Die Transaktion wird rückgängig gemacht.
                    this.conn.rollback();
                    return false;
                }
            }
        } catch (SQLException e) {
            // e.printStackTrace();
            if (this.conn != null) {
                try {
                    // Im Falle eines Fehlers machen wir die Änderungen rückgängig
                    this.conn.rollback();
                } catch (SQLException ex) {
                    // ex.printStackTrace();
                }
            }
            return false;
        } finally {
            try {
                if (this.conn != null) {
                    // Wir setzen die Verbindung wieder in den ursprünglichen Zustand zurück und schließen sie.
                    this.conn.setAutoCommit(true);
                }
            } catch (SQLException e){
                // e.printStackTrace();
            }
        }
    }
}