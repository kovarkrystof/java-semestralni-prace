package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Lokalita {
    private final String id;
    private final String nazev;
    private final String popis;
    private final Map<String, String> vychody;
    private final List<Predmet> predmety;

    private String podminkaVstupu;
    private Npc npc;

    public Lokalita(String id, String nazev, String popis, String podminkaVstupu) {
        if (id == null || id.isBlank() || nazev == null || nazev.isBlank()) {
            throw new IllegalArgumentException("ID a nazev lokality nesmi byt prazdne.");
        }
        this.id = id;
        this.nazev = nazev;
        if (popis == null) {
            this.popis = "";
        } else {
            this.popis = popis;
        }
        setPodminkaVstupu(podminkaVstupu);
        this.vychody = new HashMap<>();
        this.predmety = new ArrayList<>();
        this.npc = null;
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

    public String getPodminkaVstupu() {
        return podminkaVstupu;
    }

    public void setPodminkaVstupu(String podminkaVstupu) {
        if (podminkaVstupu == null || podminkaVstupu.isBlank()) {
            throw new IllegalArgumentException("Podminka vstupu nesmi byt prazdna.");
        }
        this.podminkaVstupu = podminkaVstupu;
    }

    public Map<String, String> getVychody() {
        return Collections.unmodifiableMap(vychody);
    }

    public void pridejVychod(String smer, String cilovaLokalitaId) {
        if (smer == null || smer.isBlank() || cilovaLokalitaId == null || cilovaLokalitaId.isBlank()) {
            throw new IllegalArgumentException("Smer a cilova lokalita nesmi byt prazdne.");
        }
        vychody.put(smer, cilovaLokalitaId);
    }

    public String getCilVychodu(String smer) {
        return vychody.get(smer);
    }

    public List<Predmet> getPredmety() {
        return Collections.unmodifiableList(predmety);
    }

    public void pridejPredmet(Predmet predmet) {
        if (predmet == null) {
            throw new IllegalArgumentException("Predmet nesmi byt null.");
        }
        predmety.add(predmet);
    }

    public Optional<Predmet> najdiPredmet(String idPredmetu) {
        if (idPredmetu == null) {
            return Optional.empty();
        }
        return predmety.stream()
                .filter(p -> p.getId().equalsIgnoreCase(idPredmetu))
                .findFirst();
    }

    public Predmet odeberPredmet(String idPredmetu) {
        Optional<Predmet> nalezeny = najdiPredmet(idPredmetu);
        if (nalezeny.isPresent()) {
            predmety.remove(nalezeny.get());
            return nalezeny.get();
        }
        return null;
    }

    public Npc getNpc() {
        return npc;
    }

    public void setNpc(Npc npc) {
        this.npc = npc;
    }

    @Override
    public String toString() {
        return nazev + " (" + id + ")";
    }
}