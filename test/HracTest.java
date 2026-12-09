import model.Hrac;
import model.Predmet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HracTest {
    Hrac hrac;
    Predmet mec;
    Predmet pochoden;

    @BeforeEach
    void setUp() {
        hrac = new Hrac();
        mec = new Predmet("mec", "Rezavy mec", "Stary mec", 20, 0, false);
        pochoden = new Predmet("pochoden", "Pochoden", "Drevena pochoden", 0, 0, false);
    }

    @Test
    void pridejPredmet() {
        for (int i = 1; i <= 5; i++) {
            Predmet vec = new Predmet("vec" + i, "Vec " + i, "Popis", 0, 0, false);
            assertTrue(hrac.pridejPredmet(vec));
        }

        Predmet sestyPredmet = new Predmet("vec6", "Vec 6", "Popis", 0, 0, false);
        assertFalse(hrac.pridejPredmet(sestyPredmet));
        assertEquals(5, hrac.getInventar().size());
    }

    @Test
    void odeberPredmet() {
        hrac.pridejPredmet(mec);
        assertTrue(hrac.najdiPredmet("mec").isPresent());

        Predmet odebrany = hrac.odeberPredmet("mec");
        assertEquals(mec, odebrany);
        assertTrue(hrac.najdiPredmet("mec").isEmpty());
    }

    @Test
    void upravZivoty() {
        hrac.upravZivoty(-30);
        assertEquals(70, hrac.getZivoty());

        hrac.upravZivoty(50);
        assertEquals(100, hrac.getZivoty());

        hrac.upravZivoty(-150);
        assertEquals(0, hrac.getZivoty());
    }

    @Test
    void getUtocnaSila() {
        assertEquals(5, hrac.getUtocnaSila());

        hrac.pridejPredmet(mec);
        assertEquals(20, hrac.getUtocnaSila());

        mec.naostri();
        assertEquals(35, hrac.getUtocnaSila());
    }

    @Test
    void maZapalenouPochoden() {
        assertFalse(hrac.maZapalenouPochoden());

        hrac.pridejPredmet(pochoden);
        assertFalse(hrac.maZapalenouPochoden());

        pochoden.setZapalena(true);
        assertTrue(hrac.maZapalenouPochoden());
    }

    @Test
    void setAktualniLokalitaId() {
        hrac.setAktualniLokalitaId("vstupni_hala");
        assertEquals("vstupni_hala", hrac.getAktualniLokalitaId());
    }
}