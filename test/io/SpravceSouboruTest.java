package io;

import model.Hrac;
import model.Lokalita;
import model.Nepritel;
import model.Predmet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class
SpravceSouboruTest {

    @Test
    void testNactiVychoziSvet() {
        SpravceSouboru spravce = new SpravceSouboru();
        Map<String, Lokalita> svet = spravce.nactiVychoziSvet();

        // 1. Overeni poctu nactenych lokalit
        assertEquals(6, svet.size(), "Svet musi obsahovat presne 6 lokalit.");

        // 2. Overeni konkretni lokality a jejich vychodu
        Lokalita nadvori = svet.get("nadvori");
        assertNotNull(nadvori);
        assertEquals("Nádvoří", nadvori.getNazev());
        assertEquals("vstupni_hala", nadvori.getCilVychodu("vychod"));

        // 3. Overeni predmetu v lokalite
        assertTrue(nadvori.najdiPredmet("pochoden").isPresent(), "V nadvori musi lezet pochoden.");
        assertTrue(nadvori.najdiPredmet("kresadlo").isPresent(), "V nadvori musi lezet kresadlo.");
    }

    @Test
    void testUlozANactiHru(@TempDir Path tempDir) {
        SpravceSouboru spravce = new SpravceSouboru();
        Map<String, Lokalita> svet = spravce.nactiVychoziSvet();

        // Priprava hrace a zmena stavu hry (odpovida Hra.java)
        Hrac hrac = new Hrac();
        Predmet pochoden = svet.get("nadvori").najdiPredmet("pochoden").orElseThrow();
        svet.get("nadvori").odeberPredmet("pochoden");
        pochoden.setZapalena(true);
        hrac.pridejPredmet(pochoden);

        hrac.setAktualniLokalitaId("knihovna");
        hrac.setZivoty(75);
        svet.get("vez").setPodminkaVstupu("zadna");

        if (svet.get("zalar").getNpc() instanceof Nepritel strazce) {
            strazce.setZivoty(10);
        }

        // Ulozeni do docasneho souboru
        Path saveSoubor = tempDir.resolve("test_save.txt");
        spravce.ulozHru(hrac, svet, saveSoubor.toString());
        assertTrue(Files.exists(saveSoubor), "Ukladaci soubor musi vzniknout.");

        // Vytvoreni noveho hrace ve vychozim stavu a nacteni ulozene hry
        Hrac novyHrac = new Hrac();
        Map<String, Lokalita> novySvet = spravce.nactiVychoziSvet();

        boolean uspesneNacteno = spravce.nactiHru(novyHrac, novySvet, saveSoubor.toString());

        assertTrue(uspesneNacteno, "Nacteni ulozene hry musi vratit true.");
        assertEquals("knihovna", novyHrac.getAktualniLokalitaId(), "Lokalita hrace se musi obnovit.");
        assertEquals(75, novyHrac.getZivoty(), "Zivoty hrace se musi obnovit.");
        assertTrue(novyHrac.maZapalenouPochoden(), "Pochoden v inventari musi zustat zapalena.");
        assertTrue(novySvet.get("nadvori").najdiPredmet("pochoden").isEmpty(), "Pochoden uz nesmi lezet v nadvori.");
        assertEquals("zadna", novySvet.get("vez").getPodminkaVstupu(), "Vez musi zustat odemcena.");

        if (novySvet.get("zalar").getNpc() instanceof Nepritel obnovenyStrazce) {
            assertEquals(10, obnovenyStrazce.getZivoty(), "Zivoty strazce se musi obnovit.");
        }
    }

    @Test
    void testNactiNeexistujiciSoubor(@TempDir Path tempDir) {
        SpravceSouboru spravce = new SpravceSouboru();
        Map<String, Lokalita> svet = spravce.nactiVychoziSvet();
        Hrac hrac = new Hrac();

        Path neexistujici = tempDir.resolve("neexistuje.txt");
        assertFalse(spravce.nactiHru(hrac, svet, neexistujici.toString()),
                "Pri neexistujicim souboru musi metoda vratit false.");
    }
}