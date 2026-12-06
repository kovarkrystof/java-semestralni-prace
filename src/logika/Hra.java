package logika;

import io.SpravceSouboru;
import model.Hrac;
import model.Lokalita;
import model.Nepritel;
import model.Npc;
import model.Predmet;

import java.util.Map;
import java.util.Optional;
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

        String vychody = "zadne";
        if (!aktualni.getVychody().isEmpty()) {
            vychody = aktualni.getVychody().keySet().stream().collect(Collectors.joining(", "));
        }

        String predmety = "zadne";
        if (!aktualni.getPredmety().isEmpty()) {
            predmety = "";
            for (Predmet predmet : aktualni.getPredmety()) {
                predmety = predmety + predmet.getNazev() + " (" + predmet.getId() + ") ";
            }
            predmety = predmety.trim();
        }

        String postavy = "zadne";
        Npc npc = aktualni.getNpc();
        if (npc != null) {
            postavy = npc.getJmeno() + " (" + npc.getId() + ")";
        }

        return "\n--- " + aktualni.getNazev().toUpperCase() + " ---\n"
                + aktualni.getPopis() + "\n"
                + "Vychody: " + vychody + "\n"
                + "Predmety: " + predmety + "\n"
                + "Postavy: " + postavy;
    }

    public String zpracujPrikaz(String vstup) {
        if (vstup == null || vstup.trim().isEmpty()) {
            return "Zadej nejaky prikaz.";
        }

        String[] slova = vstup.trim().toLowerCase().split("\\s+");
        String prikaz = slova[0];

        if (prikaz.equals("jdi")) {
            return prikazJdi(slova);
        } else if (prikaz.equals("prohledni")) {
            return prikazProhledni(slova);
        } else if (prikaz.equals("vezmi")) {
            return prikazVezmi(slova);
        } else if (prikaz.equals("poloz")) {
            return prikazPoloz(slova);
        } else if (prikaz.equals("inventar")) {
            return prikazInventar();
        } else {
            return "Neznamy prikaz.";
        }
    }

    private String prikazJdi(String[] slova) {
        if (slova.length < 2) {
            return "Kam chces jit? Zadej smer.";
        }

        String smer = slova[1];
        Lokalita aktualni = svet.get(hrac.getAktualniLokalitaId());
        String cilId = aktualni.getCilVychodu(smer);

        if (cilId == null) {
            return "Tudy cesta nevede.";
        }

        Lokalita cilova = svet.get(cilId);
        if (cilova.getPodminkaVstupu().equals("zamceno")) {
            return "Dvere do veze jsou zamcene. Potrebujes zlaty klic.";
        }

        if (cilova.getPodminkaVstupu().equals("tma") && !hrac.maZapalenouPochoden()) {
            return "Je tam tma! Bez zapalene pochodne tam nemuzes.";
        }

        hrac.setAktualniLokalitaId(cilId);
        return vypisAktualniLokalitu();
    }

    private String prikazProhledni(String[] slova) {
        if (slova.length < 2) {
            return vypisAktualniLokalitu();
        }

        String idPredmetu = slova[1];
        Lokalita aktualni = svet.get(hrac.getAktualniLokalitaId());

        Optional<Predmet> predmetVLokalite = aktualni.najdiPredmet(idPredmetu);
        if (predmetVLokalite.isPresent()) {
            return predmetVLokalite.get().getPopis();
        }

        Optional<Predmet> predmetVBatohu = hrac.najdiPredmet(idPredmetu);
        if (predmetVBatohu.isPresent()) {
            return predmetVBatohu.get().getPopis();
        }

        return "Takovy predmet tu ani v batohu nevidis.";
    }

    private String prikazVezmi(String[] slova) {
        if (slova.length < 2) {
            return "Co chces vzit?";
        }

        String idPredmetu = slova[1];
        Lokalita aktualni = svet.get(hrac.getAktualniLokalitaId());

        if (aktualni.getId().equals("zalar") && idPredmetu.equals("klic")) {
            Npc npc = aktualni.getNpc();
            if (npc instanceof Nepritel) {
                Nepritel strazce = (Nepritel) npc;
                if (strazce.isNazivu()) {
                    return "Kostlivy strazce ti brani vzit klic! Nejprve ho musis porazit.";
                }
            }
        }

        Optional<Predmet> nalezeny = aktualni.najdiPredmet(idPredmetu);
        if (nalezeny.isEmpty()) {
            return "Tento predmet tu neni.";
        }

        Predmet predmet = nalezeny.get();
        boolean povedloSe = hrac.pridejPredmet(predmet);
        if (!povedloSe) {
            return "Batoh je plny! Maximalni kapacita je 5 predmetu.";
        }

        aktualni.odeberPredmet(idPredmetu);
        return "Sebral jsi: " + predmet.getNazev();
    }

    private String prikazPoloz(String[] slova) {
        if (slova.length < 2) {
            return "Co chces polozit?";
        }

        String idPredmetu = slova[1];
        Lokalita aktualni = svet.get(hrac.getAktualniLokalitaId());

        Optional<Predmet> vBatohu = hrac.najdiPredmet(idPredmetu);
        if (vBatohu.isEmpty()) {
            return "Tento predmet nemas v batohu.";
        }

        Predmet predmet = vBatohu.get();
        if (aktualni.getId().equals("zalar") && idPredmetu.equals("pochoden") && predmet.isZapalena()) {
            return "V temnem zalari nemuzes polozit zapalenou pochoden!";
        }

        hrac.odeberPredmet(idPredmetu);
        aktualni.pridejPredmet(predmet);
        return "Polozil jsi: " + predmet.getNazev();
    }

    private String prikazInventar() {
        int pocet = hrac.getInventar().size();
        int volnaMista = hrac.getKapacitaInventare() - pocet;

        String seznam = "prazdny";
        if (pocet > 0) {
            seznam = "";
            for (Predmet predmet : hrac.getInventar()) {
                seznam = seznam + predmet.getNazev() + " (" + predmet.getId() + ") ";
            }
            seznam = seznam.trim();
        }

        return "Zivoty: " + hrac.getZivoty() + "/100\n"
                + "Inventar (" + pocet + "/" + hrac.getKapacitaInventare() + ", volna mista: " + volnaMista + "): " + seznam;
    }
}
