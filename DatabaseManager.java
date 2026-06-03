package serwis;

import java.io.*;
import java.util.ArrayList;
import java.util.List;


public class DatabaseManager {

    private static final String DB_FILE = "serwis.db";


    private static String wykonajSQL(String sql) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder("sqlite3", DB_FILE);
        pb.redirectErrorStream(true);

        Process proc = pb.start();


        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                proc.getOutputStream(), "UTF-8"))) {
            pw.println(sql);
            pw.println(".quit");
        }


        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                proc.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }

        proc.waitFor();
        return sb.toString().trim();
    }


    public static void inicjalizuj() {
        String sql = "CREATE TABLE IF NOT EXISTS zgloszenia (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                     "sprzet TEXT NOT NULL," +
                     "koszt_naprawy REAL NOT NULL);";
        try {
            wykonajSQL(sql);
        } catch (Exception e) {
            throw new RuntimeException("Błąd inicjalizacji bazy: " + e.getMessage(), e);
        }
    }


    public static List<Zgloszenie> pobierzWszystkie() {
        List<Zgloszenie> lista = new ArrayList<>();

        String sql = ".separator \"|\"\nSELECT id, sprzet, koszt_naprawy FROM zgloszenia ORDER BY id;";
        try {
            String wynik = wykonajSQL(sql);
            if (wynik.isEmpty()) return lista;

            for (String linia : wynik.split("\n")) {
                linia = linia.trim();
                if (linia.isEmpty()) continue;
                String[] czesci = linia.split("\\|", 3);
                if (czesci.length < 3) continue;
                int    id    = Integer.parseInt(czesci[0].trim());
                String sprzet = czesci[1].trim();
                double koszt  = Double.parseDouble(czesci[2].trim());
                lista.add(new Zgloszenie(id, sprzet, koszt));
            }
        } catch (Exception e) {
            throw new RuntimeException("Błąd pobierania danych: " + e.getMessage(), e);
        }
        return lista;
    }


    public static void dodaj(String sprzet, double kosztNaprawy) {

        String bezpiecznySprzet = sprzet.replace("'", "''");
        String sql = String.format(
            java.util.Locale.US,
            "INSERT INTO zgloszenia (sprzet, koszt_naprawy) VALUES ('%s', %.2f);",
            bezpiecznySprzet, kosztNaprawy
        );
        try {
            wykonajSQL(sql);
        } catch (Exception e) {
            throw new RuntimeException("Błąd zapisu danych: " + e.getMessage(), e);
        }
    }
}
