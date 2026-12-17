package io;

import model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class SpravceSouboru {

    public Map<String, Lokalita> nactiVychoziSvet() {
        Map<String, Lokalita> svet = new HashMap<>();

        // 1. Nacteni lokalit
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("lokality.csv")) {
            if (is == null) {
                throw new FileNotFoundException("Soubor lokality.csv nebyl nalezen v resources.");
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                br.readLine(); // preskoceni hlavicky
                String radek;
                 while ((radek = br.readLine()) != null) {
                    if (radek.isBlank()) continue;
                    String[] casti = radek.split(";", -1);
                    String id = casti[0].trim();
                    String nazev = casti[1].trim();
                    String popis = casti[2].trim();
                    String vychodyText = casti[3].trim();
                    String podminkaVstupu = casti[4].trim();

                    Lokalita lokalita = new Lokalita(id, nazev, popis, podminkaVstupu);

                    if (!vychodyText.isEmpty()) {
                        for (String vychod : vychodyText.split(",")) {
                            String[] par = vychod.split(":");
                            if (par.length == 2) {
                                lokalita.pridejVychod(par[0].trim(), par[1].trim());
                            }
                        }
                    }
                    svet.put(id, lokalita);
                }
            }
        } catch (Exception e) {
            System.err.println("Chyba pri nacitani lokalit: " + e.getMessage());
        }

        // 2. Nacteni predmetu
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("predmety.csv")) {
            if (is == null) {
                throw new FileNotFoundException("Soubor predmety.csv nebyl nalezen v resources.");
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                br.readLine(); // preskoceni hlavicky
                String radek;
                while ((radek = br.readLine()) != null) {
                    if (radek.isBlank()) continue;
                    String[] casti = radek.split(";", -1);
                    String id = casti[0].trim();
                    String nazev = casti[1].trim();
                    String lokalitaId = casti[2].trim();
                    String popis = casti[3].trim();
                    int utok = Integer.parseInt(casti[4].trim());
                    int leceni = Integer.parseInt(casti[5].trim());
                    boolean spotrebitelny = Boolean.parseBoolean(casti[6].trim());

                    Predmet predmet = new Predmet(id, nazev, popis, utok, leceni, spotrebitelny);
                    Lokalita lokalita = svet.get(lokalitaId);
                    if (lokalita != null) {
                        lokalita.pridejPredmet(predmet);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Chyba pri nacitani predmetu: " + e.getMessage());
        }

        // 3. Nacteni NPC
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("npc.csv")) {
            if (is == null) {
                throw new FileNotFoundException("Soubor npc.csv nebyl nalezen v resources.");
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                br.readLine(); // preskoceni hlavicky
                String radek;
                while ((radek = br.readLine()) != null) {
                    if (radek.isBlank()) continue;
                    String[] casti = radek.split(";", -1);
                    String id = casti[0].trim();
                    String jmeno = casti[1].trim();
                    String typ = casti[2].trim();
                    String lokalitaId = casti[3].trim();
                    int zivoty = Integer.parseInt(casti[4].trim());
                    int utok = Integer.parseInt(casti[5].trim());
                    String dialog = casti[6].trim();

                    Npc npc;
                    if ("NEPRITEL".equalsIgnoreCase(typ)) {
                        npc = new Nepritel(id, jmeno, dialog, zivoty, utok);
                    } else {
                        npc = new PratelskeNpc(id, jmeno, dialog);
                    }

                    Lokalita lokalita = svet.get(lokalitaId);
                    if (lokalita != null) {
                        lokalita.setNpc(npc);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Chyba pri nacitani NPC: " + e.getMessage());
        }

        return svet;
    }

    public void ulozHru(Hrac hrac, Map<String, Lokalita> svet, String cestaSouboru) {
        try (BufferedWriter bw = Files.newBufferedWriter(Path.of(cestaSouboru), StandardCharsets.UTF_8)) {
            bw.write("lokalita=" + hrac.getAktualniLokalitaId());
            bw.newLine();

            bw.write("zivoty=" + hrac.getZivoty());
            bw.newLine();

            String inventarIds = hrac.getInventar().stream()
                    .map(Predmet::getId)
                    .collect(Collectors.joining(","));
            bw.write("inventar=" + inventarIds);
            bw.newLine();

            bw.write("pochodenZapalena=" + hrac.maZapalenouPochoden());
            bw.newLine();

            boolean mecNaostreny = najdiPredmetKdekoli(hrac, svet, "mec")
                    .map(p -> p.getUtok() >= 35)
                    .orElse(false);
            bw.write("mecNaostreny=" + mecNaostreny);
            bw.newLine();

            Lokalita vez = svet.get("vez");
            String vezPodminka = (vez != null) ? vez.getPodminkaVstupu() : "zamceno";
            bw.write("vezPodminka=" + vezPodminka);
            bw.newLine();

            int strazceZivoty = 0;
            Lokalita zalar = svet.get("zalar");
            if (zalar != null && zalar.getNpc() instanceof Nepritel nepritel) {
                strazceZivoty = nepritel.getZivoty();
            }
            bw.write("strazceZivoty=" + strazceZivoty);
            bw.newLine();

            boolean ucenecSplneno = false;
            Lokalita knihovna = svet.get("knihovna");
            if (knihovna != null && knihovna.getNpc() instanceof PratelskeNpc pratelskeNpc) {
                ucenecSplneno = pratelskeNpc.isUkolSplnen();
            }
            bw.write("ucenecSplneno=" + ucenecSplneno);
            bw.newLine();

            String predmetyVLokalitach = svet.values().stream()
                    .filter(l -> !l.getPredmety().isEmpty())
                    .map(l -> l.getId() + ":" + l.getPredmety().stream()
                            .map(Predmet::getId)
                            .collect(Collectors.joining(",")))
                    .collect(Collectors.joining(";"));
            bw.write("predmetyVLokalitach=" + predmetyVLokalitach);
            bw.newLine();

        } catch (IOException e) {
            System.err.println("Chyba pri ukladani hry: " + e.getMessage());
        }
    }

    public boolean nactiHru(Hrac hrac, Map<String, Lokalita> svet, String cestaSouboru) {
        Path cesta = Path.of(cestaSouboru);
        if (!Files.exists(cesta)) {
            return false;
        }

        try {
            Map<String, String> data = new HashMap<>();
            for (String radek : Files.readAllLines(cesta, StandardCharsets.UTF_8)) {
                int idx = radek.indexOf('=');
                if (idx > 0) {
                    data.put(radek.substring(0, idx).trim(), radek.substring(idx + 1).trim());
                }
            }

            // Reset sveta na vychozi stav a ziskani vsech vychozich predmetu
            Map<String, Lokalita> vychoziSvet = nactiVychoziSvet();
            Map<String, Predmet> vsechnyPredmety = new HashMap<>();
            for (Lokalita lok : vychoziSvet.values()) {
                for (Predmet p : new ArrayList<>(lok.getPredmety())) {
                    vsechnyPredmety.put(p.getId(), p);
                    lok.odeberPredmet(p.getId());
                }
            }

            // Prepsani predane mapy svet
            svet.clear();
            svet.putAll(vychoziSvet);

            // Vycisteni inventare hrace
            List<String> stareIds = hrac.getInventar().stream()
                    .map(Predmet::getId)
                    .toList();
            for (String id : stareIds) {
                hrac.odeberPredmet(id);
            }

            // Obnova stavu hrace
            if (data.containsKey("lokalita")) {
                hrac.setAktualniLokalitaId(data.get("lokalita"));
            }
            if (data.containsKey("zivoty")) {
                hrac.setZivoty(Integer.parseInt(data.get("zivoty")));
            }

            // Obnova stavu predmetu
            boolean pochodenZapalena = Boolean.parseBoolean(data.getOrDefault("pochodenZapalena", "false"));
            if (vsechnyPredmety.containsKey("pochoden")) {
                vsechnyPredmety.get("pochoden").setZapalena(pochodenZapalena);
            }

            boolean mecNaostreny = Boolean.parseBoolean(data.getOrDefault("mecNaostreny", "false"));
            if (mecNaostreny && vsechnyPredmety.containsKey("mec")) {
                vsechnyPredmety.get("mec").naostri();
            }

            // Vlozeni predmetu do inventare hrace
            String inventarText = data.getOrDefault("inventar", "");
            if (!inventarText.isEmpty()) {
                for (String id : inventarText.split(",")) {
                    Predmet p = vsechnyPredmety.get(id.trim());
                    if (p != null) {
                        hrac.pridejPredmet(p);
                    }
                }
            }

            // Rozmisteni predmetu v lokalitach
            String lokPredmetyText = data.getOrDefault("predmetyVLokalitach", "");
            if (!lokPredmetyText.isEmpty()) {
                for (String zaznam : lokPredmetyText.split(";")) {
                    String[] par = zaznam.split(":");
                    if (par.length == 2) {
                        Lokalita lok = svet.get(par[0].trim());
                        if (lok != null) {
                            for (String pid : par[1].split(",")) {
                                Predmet p = vsechnyPredmety.get(pid.trim());
                                if (p != null) {
                                    lok.pridejPredmet(p);
                                }
                            }
                        }
                    }
                }
            }

            // Obnova stavu dveri veze a NPC
            Lokalita vez = svet.get("vez");
            if (vez != null && data.containsKey("vezPodminka")) {
                vez.setPodminkaVstupu(data.get("vezPodminka"));
            }

            Lokalita zalar = svet.get("zalar");
            if (zalar != null && zalar.getNpc() instanceof Nepritel nepritel && data.containsKey("strazceZivoty")) {
                nepritel.setZivoty(Integer.parseInt(data.get("strazceZivoty")));
            }

            Lokalita knihovna = svet.get("knihovna");
            if (knihovna != null && knihovna.getNpc() instanceof PratelskeNpc pratelskeNpc && data.containsKey("ucenecSplneno")) {
                pratelskeNpc.setUkolSplnen(Boolean.parseBoolean(data.get("ucenecSplneno")));
            }

            return true;
        } catch (Exception e) {
            System.err.println("Chyba pri nacitani hry: " + e.getMessage());
            return false;
        }
    }

    private Optional<Predmet> najdiPredmetKdekoli(Hrac hrac, Map<String, Lokalita> svet, String idPredmetu) {
        Optional<Predmet> vBatohu = hrac.najdiPredmet(idPredmetu);
        if (vBatohu.isPresent()) {
            return vBatohu;
        }
        return svet.values().stream()
                .flatMap(l -> l.getPredmety().stream())
                .filter(p -> p.getId().equals(idPredmetu))
                .findFirst();
    }
}