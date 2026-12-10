import logika.Hra;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class   PruchodHrouTest {

    @Test
    public void testKompletniPruchodHrouDoVyhry() {
        Hra hra = new Hra();
        assertFalse(hra.isKonecHry());
        assertFalse(hra.isVyhra());

        hra.zpracujPrikaz("vezmi pochoden");
        hra.zpracujPrikaz("vezmi kresadlo");
        hra.zpracujPrikaz("pouzij kresadlo pochoden");

        hra.zpracujPrikaz("jdi vychod");
        hra.zpracujPrikaz("jdi jih");
        hra.zpracujPrikaz("vezmi mec");

        hra.zpracujPrikaz("jdi sever");
        hra.zpracujPrikaz("jdi sever");
        hra.zpracujPrikaz("mluv ucenec");
        assertEquals(35, hra.getHrac().getUtocnaSila());

        hra.zpracujPrikaz("jdi jih");
        hra.zpracujPrikaz("jdi jih");
        hra.zpracujPrikaz("jdi dolu");

        hra.zpracujPrikaz("utok");
        hra.zpracujPrikaz("utok");
        hra.zpracujPrikaz("utok");
        hra.zpracujPrikaz("vezmi klic");

        hra.zpracujPrikaz("jdi nahoru");
        hra.zpracujPrikaz("jdi sever");
        hra.zpracujPrikaz("pouzij klic dvere");
        hra.zpracujPrikaz("jdi vychod");

        hra.zpracujPrikaz("mluv princezna");

        assertTrue(hra.isKonecHry());
        assertTrue(hra.isVyhra());
    }
}