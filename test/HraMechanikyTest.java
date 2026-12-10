import logika.Hra;
import model.Hrac;
import model.Lokalita;
import model.Predmet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HraMechanikyTest {
    private Hra hra;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
    }

    @Test
    public void testPohybMeziLokalitamiANeexistujiciSmer() {
        assertEquals("nadvori", hra.getHrac().getAktualniLokalitaId());

        hra.zpracujPrikaz("jdi vychod");
        assertEquals("vstupni_hala", hra.getHrac().getAktualniLokalitaId());

        String odpoved = hra.zpracujPrikaz("jdi severozapad");
        assertEquals("Tudy cesta nevede.", odpoved);
        assertEquals("vstupni_hala", hra.getHrac().getAktualniLokalitaId());
    }

    @Test
    public void testZamceneDvereDoVezeNepustiBezKlice() {
        hra.zpracujPrikaz("jdi vychod");
        assertEquals("vstupni_hala", hra.getHrac().getAktualniLokalitaId());

        String odpoved = hra.zpracujPrikaz("jdi vychod");
        assertEquals("Dvere do veze jsou zamcene. Potrebujes zlaty klic.", odpoved);
        assertEquals("vstupni_hala", hra.getHrac().getAktualniLokalitaId());
    }

    @Test
    public void testDoZalaruNelzeBezZapalenePochodne() {
        hra.zpracujPrikaz("jdi vychod");
        hra.zpracujPrikaz("jdi jih");
        assertEquals("zbrojnice", hra.getHrac().getAktualniLokalitaId());

        String odpoved = hra.zpracujPrikaz("jdi dolu");
        assertEquals("Je tam tma! Bez zapalene pochodne tam nemuzes.", odpoved);
        assertEquals("zbrojnice", hra.getHrac().getAktualniLokalitaId());
    }

    @Test
    public void testKapacitaInventareMax5Predmetu() {
        Hrac hrac = hra.getHrac();
        for (int i = 1; i <= 5; i++) {
            boolean pridano = hrac.pridejPredmet(new Predmet("vec" + i, "Vec " + i, "Popis", 0, 0, false));
            assertTrue(pridano);
        }
        assertEquals(5, hrac.getInventar().size());

        Lokalita nadvori = hra.getSvet().get("nadvori");
        nadvori.pridejPredmet(new Predmet("navic", "Vec navic", "Popis", 0, 0, false));

        String odpoved = hra.zpracujPrikaz("vezmi navic");
        assertEquals("Batoh je plny! Maximalni kapacita je 5 predmetu.", odpoved);
        assertEquals(5, hrac.getInventar().size());
    }

    @Test
    public void testZapaleniPochodneKresadlem() {
        hra.zpracujPrikaz("vezmi pochoden");
        hra.zpracujPrikaz("vezmi kresadlo");
        assertFalse(hra.getHrac().maZapalenouPochoden());

        hra.zpracujPrikaz("pouzij kresadlo pochoden");
        assertTrue(hra.getHrac().maZapalenouPochoden());
    }

    @Test
    public void testLeceniLektvarem() {
        hra.getHrac().upravZivoty(-60);
        assertEquals(40, hra.getHrac().getZivoty());

        hra.zpracujPrikaz("jdi vychod");
        hra.zpracujPrikaz("jdi jih");
        hra.zpracujPrikaz("vezmi lektvar");
        hra.zpracujPrikaz("pouzij lektvar");

        assertEquals(90, hra.getHrac().getZivoty());
        assertTrue(hra.getHrac().najdiPredmet("lektvar").isEmpty());
    }

    @Test
    public void testNaostreniMeceUUcence() {
        hra.zpracujPrikaz("jdi vychod");
        hra.zpracujPrikaz("jdi jih");
        hra.zpracujPrikaz("vezmi mec");
        assertEquals(20, hra.getHrac().getUtocnaSila());

        hra.zpracujPrikaz("jdi sever");
        hra.zpracujPrikaz("jdi sever");
        hra.zpracujPrikaz("mluv ucenec");

        assertEquals(35, hra.getHrac().getUtocnaSila());
    }

    @Test
    public void testSoubojSeStrazcemAKlic() {
        hra.zpracujPrikaz("vezmi pochoden");
        hra.zpracujPrikaz("vezmi kresadlo");
        hra.zpracujPrikaz("pouzij kresadlo pochoden");
        hra.zpracujPrikaz("jdi vychod");
        hra.zpracujPrikaz("jdi jih");
        hra.zpracujPrikaz("vezmi mec");

        hra.zpracujPrikaz("jdi sever");
        hra.zpracujPrikaz("jdi sever");
        hra.zpracujPrikaz("mluv ucenec");
        hra.zpracujPrikaz("jdi jih");
        hra.zpracujPrikaz("jdi jih");

        hra.zpracujPrikaz("jdi dolu");

        String pokusPredBojem = hra.zpracujPrikaz("vezmi klic");
        assertEquals("Kostlivy strazce ti brani vzit klic! Nejprve ho musis porazit.", pokusPredBojem);

        hra.zpracujPrikaz("utok");
        hra.zpracujPrikaz("utok");
        hra.zpracujPrikaz("utok");

        String pokusPoBoji = hra.zpracujPrikaz("vezmi klic");
        assertEquals("Sebral jsi: Zlatý klíč", pokusPoBoji);
        assertTrue(hra.getHrac().najdiPredmet("klic").isPresent());
    }



}
