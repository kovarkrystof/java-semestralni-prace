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
        } else if (prikaz.equals("pouzij")) {
            return prikazPouzij(slova);
        } else if (prikaz.equals("mluv")) {
            return prikazMluv(slova);
        } else if (prikaz.equals("utok")) {
            return prikazUtok();
        } else if (prikaz.equals("uloz")) {
            spravceSouboru.ulozHru(hrac, svet, "save.txt");
            return "Hra byla ulozena.";
        } else if (prikaz.equals("nacti")) {
            boolean nacteno = spravceSouboru.nactiHru(hrac, svet, "save.txt");
            if (nacteno) {
                return "Hra byla nactena.\n" + vypisAktualniLokalitu();
            } else {
                return "Nepodarilo se nacist ulozenou hru.";
            }
        } else if (prikaz.equals("napoveda")) {
            return "Dostupne prikazy: jdi <smer>, prohledni [predmet], vezmi <predmet>, poloz <predmet>, pouzij <predmet> [cil], mluv <postava>, utok, inventar, uloz, nacti, napoveda, konec";
        } else if (prikaz.equals("konec")) {
            konecHry = true;
            return "Hra byla ukoncena.";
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
    private String prikazPouzij(String[] slova) {
        if (slova.length < 2) {
            return "Co chces pouzit?";
        }

        String predmetId = slova[1];

        if (predmetId.equals("lektvar")) {
            Optional<Predmet> lektvar = hrac.najdiPredmet("lektvar");
            if (lektvar.isEmpty()) {
                return "Nemas zadny lektvar.";
            }
            hrac.upravZivoty(50);
            hrac.odeberPredmet("lektvar");
            return "Vypil jsi lecivy lektvar. Aktualni zivoty: " + hrac.getZivoty() + "/100.";
        }

        if (predmetId.equals("kresadlo")) {
            if (slova.length < 3 || !slova[2].equals("pochoden")) {
                return "Na co chces kresadlo pouzit? Zkus: pouzij kresadlo pochoden";
            }
            Optional<Predmet> kresadlo = hrac.najdiPredmet("kresadlo");
            Optional<Predmet> pochoden = hrac.najdiPredmet("pochoden");
            if (kresadlo.isEmpty() || pochoden.isEmpty()) {
                return "Musis mit v batohu kresadlo i pochoden.";
            }
            pochoden.get().setZapalena(true);
            return "Kresadlem jsi zapalil pochoden! Nyni osvetluje cestu.";
        }

        if (predmetId.equals("klic")) {
            if (slova.length < 3 || !slova[2].equals("dvere")) {
                return "Na co chces klic pouzit? Zkus: pouzij klic dvere";
            }
            Optional<Predmet> klic = hrac.najdiPredmet("klic");
            if (klic.isEmpty()) {
                return "Nemas zlaty klic.";
            }
            Lokalita aktualni = svet.get(hrac.getAktualniLokalitaId());
            if  (!aktualni.getId().equals("vstupni_hala")) {
                return "Tady nejsou zadne zamcene dvere.";
            }
            Lokalita vez = svet.get("vez");
            vez.setPodminkaVstupu("zadna");
            hrac.odeberPredmet("klic");
            return "Odemkl jsi tezke dvere do komnaty ve vezi!";
        }

        return "Tento predmet nelze takto pouzit.";
    }

    private String prikazMluv(String[] slova) {
        if (slova.length < 2) {
            return "S kym chces mluvit?";
        }

        String idPostavy = slova[1];
        Lokalita aktualni = svet.get(hrac.getAktualniLokalitaId());
        Npc npc = aktualni.getNpc();

        if (npc == null || !npc.getId().equals(idPostavy)) {
            return "Takova postava tu neni.";
        }

        String odpoved = npc.interaguj(hrac);
        if (idPostavy.equals("princezna")) {
            vyhra = true;
            konecHry = true;
        }
        return odpoved;
    }

    private String prikazUtok() {
        Lokalita aktualni = svet.get(hrac.getAktualniLokalitaId());
        Npc npc = aktualni.getNpc();

        if (!(npc instanceof Nepritel)) {
            return "Neni tu zadny nepritel, na ktereho bys mohl zautocit.";
        }

        Nepritel nepritel = (Nepritel) npc;
        if (!nepritel.isNazivu()) {
            return nepritel.getJmeno() + " je jiz porazen.";
        }

        int utokHrace = hrac.getUtocnaSila();
        nepritel.utrpPoskozeni(utokHrace);
        String zprava = "Zautocil jsi na nepritele (" + nepritel.getJmeno() + ") za " + utokHrace + " poskozeni.";

        if (!nepritel.isNazivu()) {
            return zprava + "\n" + nepritel.getJmeno() + " byl porazen! Cesta ke klici je volna.";
        }

        int utokNepritele = nepritel.getUtocnaSila();
        hrac.upravZivoty(-utokNepritele);
        zprava = zprava + "\n" + nepritel.getJmeno() + " prezil (zbyva mu " + nepritel.getZivoty() + " HP) a oplatil ti uder za " + utokNepritele + " HP!"
                + "\nTvoje zivoty: " + hrac.getZivoty() + "/100.";

        if (hrac.getZivoty() <= 0) {
            konecHry = true;
            zprava = zprava + "\nZemrel jsi v boji. Konec hry.";
        }

        return zprava;
    }
}
