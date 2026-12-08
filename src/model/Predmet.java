package model;

public class Predmet {
    public static final int UTOK_NAOSTRENEHO_MECE = 35;

    private final String id;
    private final String popis;
    private final int leceni;
    private final boolean spotrebitelny;

    private String nazev;
    private int utok;
    private boolean zapalena;

    public Predmet(String id, String nazev, String popis, int utok, int leceni, boolean spotrebitelny) {
        if (id == null || id.isBlank() || nazev == null || nazev.isBlank()) {
            throw new IllegalArgumentException("ID a nazev predmetu nesmi byt prazdne.");
        }
        if (utok < 0 || leceni < 0) {
            throw new IllegalArgumentException("Utok a leceni nesmi byt zaporne.");
        }
        this.id = id;
        this.nazev = nazev;
        if (popis == null) {
            this.popis = "";
        } else {
            this.popis = popis;
        }
        this.utok = utok;
        this.leceni = leceni;
        this.spotrebitelny = spotrebitelny;
        this.zapalena = false;
    }

    public String getId() {
        return id;
    }

    public String getNazev() {
        return nazev;
    }

    public String getPopis() {
        return popis;
    }

    public int getUtok() {
        return utok;
    }

    public int getLeceni() {
        return leceni;
    }

    public boolean isSpotrebitelny() {
        return spotrebitelny;
    }

    public boolean isZapalena() {
        return zapalena;
    }

    public void setZapalena(boolean zapalena) {
        this.zapalena = zapalena;
    }

    // Zmeni stav mece po naostreni u ucence.
    public void naostri() {
        this.nazev = "Naostřený meč";
        this.utok = UTOK_NAOSTRENEHO_MECE;
    }

    @Override
    public String toString() {
        return nazev + " (" + id + ")";
    }
}