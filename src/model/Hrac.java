package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Hrac {
    public static final int MAX_ZIVOTY = 100;
    public static final int MIN_ZIVOTY = 0;
    public static final int ZAKLADNI_UTOK = 5;
    public static final int KAPACITA_INVENTARE = 5;
    public static final String VYCHOZI_LOKALITA = "nadvori";

    private final List<Predmet> inventar;

    private String aktualniLokalitaId;
    private int zivoty;

    public Hrac() {
        this.aktualniLokalitaId = VYCHOZI_LOKALITA;
        this.zivoty = MAX_ZIVOTY;
        this.inventar = new ArrayList<>();
    }

    public String getAktualniLokalitaId() {
        return aktualniLokalitaId;
    }

    public void setAktualniLokalitaId(String aktualniLokalitaId) {
        if (aktualniLokalitaId == null || aktualniLokalitaId.isBlank()) {
            throw new IllegalArgumentException("ID lokality nesmi byt prazdne.");
        }
        this.aktualniLokalitaId = aktualniLokalitaId;
    }

    public int getZivoty() {
        return zivoty;
    }

    public void setZivoty(int zivoty) {
        this.zivoty = Math.max(MIN_ZIVOTY, Math.min(MAX_ZIVOTY, zivoty));
    }

    public void upravZivoty(int zmena) {
        setZivoty(this.zivoty + zmena);
    }

    public List<Predmet> getInventar() {
        return Collections.unmodifiableList(inventar);
    }

    public int getKapacitaInventare() {
        return KAPACITA_INVENTARE;
    }

    public boolean pridejPredmet(Predmet predmet) {
        if (predmet == null || inventar.size() >= KAPACITA_INVENTARE) {
            return false;
        }
        inventar.add(predmet);
        return true;
    }

    public Optional<Predmet> najdiPredmet(String idPredmetu) {
        if (idPredmetu == null) {
            return Optional.empty();
        }
        return inventar.stream()
                .filter(p -> p.getId().equalsIgnoreCase(idPredmetu))
                .findFirst();
    }

    public Predmet odeberPredmet(String idPredmetu) {
        Optional<Predmet> nalezeny = najdiPredmet(idPredmetu);
        if (nalezeny.isPresent()) {
            inventar.remove(nalezeny.get());
            return nalezeny.get();
        }
        return null;
    }

    public boolean maZapalenouPochoden() {
        return inventar.stream()
                .anyMatch(p -> p.getId().equalsIgnoreCase("pochoden") && p.isZapalena());
    }

    public int getUtocnaSila() {
        int maxUtok = ZAKLADNI_UTOK;
        for (Predmet predmet : inventar) {
            if (predmet.getUtok() > maxUtok) {
                maxUtok = predmet.getUtok();
            }
        }
        return maxUtok;
    }

    @Override
    public String toString() {
        return "Hrac [lokalita=" + aktualniLokalitaId + ", zivoty=" + zivoty + "/" + MAX_ZIVOTY
                + ", inventar=" + inventar.size() + "/" + KAPACITA_INVENTARE + "]";
    }
}