package serwis;


public class Zgloszenie {

    private final int id;
    private final String sprzet;
    private final double kosztNaprawy;

    public Zgloszenie(int id, String sprzet, double kosztNaprawy) {
        this.id = id;
        this.sprzet = sprzet;
        this.kosztNaprawy = kosztNaprawy;
    }

    public int getId() { return id; }
    public String getSprzet() { return sprzet; }
    public double getKosztNaprawy() { return kosztNaprawy; }
}
