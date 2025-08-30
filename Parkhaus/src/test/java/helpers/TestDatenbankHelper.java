package helpers;

import parkhaus.DatabaseHelper;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// Diese Hilfsklasse bereinigt die Datenbank vor jedem Test, um die Testunabhängigkeit sicherzustellen.
public class TestDatenbankHelper {
    public static void dbReinigung() {
        String[] zuLoeschendeTabellen = {"parkplatz", "etage", "fahrzeug", "parkhaus"};

        try (Connection conn = DatabaseHelper.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            for (String tabelle : zuLoeschendeTabellen) {
                stmt.execute("DELETE FROM " + tabelle);
            }

            stmt.execute("INSERT INTO parkhaus (parkhaus_id) VALUES (1)");

        } catch (SQLException e) {
            throw new RuntimeException("Die Datenbankbereinigung ist fehlgeschlagen.", e);
        }
    }
}
