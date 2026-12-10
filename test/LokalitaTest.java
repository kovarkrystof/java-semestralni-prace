import model.Lokalita;
import model.Predmet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LokalitaTest {
    Lokalita lokalita;
    Predmet klic;

    @BeforeEach
    void setUp() {
        lokalita = new Lokalita("vstupni_hala", "Vstupni hala", "Velka kamenna hala", "zadna");
        klic = new Predmet("klic", "Zlaty klic", "Tezky zlaty klic", 0, 0, true);
    }

    @Test
    void pridejVychod() {
        lokalita.pridejVychod("sever", "vez");
        assertEquals("vez", lokalita.getCilVychodu("sever"));
        assertNull(lokalita.getCilVychodu("jih"));
    }

    @Test
    void pridejANajdiPredmet() {
        assertTrue(lokalita.najdiPredmet("klic").isEmpty());

        lokalita.pridejPredmet(klic);
        assertTrue(lokalita.najdiPredmet("klic").isPresent());
        assertEquals(1, lokalita.getPredmety().size());
    }

    @Test
    void odeberPredmet() {
        lokalita.pridejPredmet(klic);

        Predmet odebrany = lokalita.odeberPredmet("klic");
        assertEquals(klic, odebrany);
        assertTrue(lokalita.najdiPredmet("klic").isEmpty());
        assertNull(lokalita.odeberPredmet("neexistuje"));
    }

    @Test
    void setPodminkaVstupu() {
        assertEquals("zadna", lokalita.getPodminkaVstupu());

        lokalita.setPodminkaVstupu("zamceno");
        assertEquals("zamceno", lokalita.getPodminkaVstupu());
    }
}