package logika;

import io.SpravceSouboru;
import model.Hrac;
import model.Lokalita;
import model.Npc;

import java.util.Map;
import java.util.stream.Collectors;

public class Hra {

    private Map<String, Lokalita> svet;
    private Hrac hrac;
    private SpravceSouboru spravceSouboru;
    private boolean konecHry;
    private boolean vyhra;

    public Hra() {
        this.spravceSouboru = new SpravceSouboru();
        this.svet = spravceSouboru.nactiVychoziSvet();
        this.hrac = new Hrac();
        this.konecHry = false;
        this.vyhra = false;
    }

    public boolean isKonecHry() {
        return konecHry;
    }

    public boolean isVyhra() {
        return vyhra;
    }

    public Hrac getHrac() {
        return hrac;
    }

    public Map<String, Lokalita> getSvet() {
        return svet;
    }

    public String vypisAktualniLokalitu() {
        Lokalita aktualni = svet.get(hrac.getAktualniLokalitaId());
        if (aktualni == null) {
            return "Chyba: Aktualni lokalita neexistuje.";
        }
        String vychody;
        if (aktualni.getVychody().isEmpty()) {
            vychody = "zadne";
        } else {
            vychody = aktualni.getVychody().keySet().stream()
                    .collect(Collectors.joining(", "));
        }

}
