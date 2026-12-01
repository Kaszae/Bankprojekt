package bankprojekt.basisdaten;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Girokonto;
import bankprojekt.basisdaten.Waehrung;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * testet die Methode Waehrungswechsel in der Klasse Girokonto
 */
public class GirokontoTest {
    Girokonto girokonto;
    Girokonto girokonto2;

    /**
     * legt vor jedem Test ein neues, leeres Girokonto an
     */
    @BeforeEach
    public void setUp() {
        girokonto = new Girokonto();
    }

    /**
     * Wechsel von Euro in Lew
     */
    @Test
    public void euroInLew() {
        girokonto.einzahlen(new Geldbetrag(5000));
        girokonto.waehrungswechsel(Waehrung.LEW);

        girokonto2 = new Girokonto();
        Geldbetrag kontostandLew = new Geldbetrag(9779.915, Waehrung.LEW);
        Geldbetrag dispo = new Geldbetrag(977.91, Waehrung.LEW);
        girokonto2.einzahlen(kontostandLew);
        girokonto2.setDispo(dispo);

        assertEquals(girokonto2.getKontostand().getBetrag(), girokonto.getKontostand().getBetrag(), 1);
        assertEquals(girokonto2.getDispo().getBetrag(), girokonto.getDispo().getBetrag(),1);
    }

    /**
     * Best Case
     * Wechsel von Euro in Euro
     */
    @Test
    public void euroInEuro() {
        girokonto.einzahlen(new Geldbetrag(877));
        girokonto.waehrungswechsel(Waehrung.EURO);

        girokonto2 = new Girokonto();
        Geldbetrag kontostandEuro = new Geldbetrag(877, Waehrung.EURO);
        Geldbetrag dispo = new Geldbetrag(500, Waehrung.EURO);
        girokonto2.einzahlen(kontostandEuro);
        girokonto2.setDispo(dispo);

        assertEquals(girokonto2.getKontostand().getBetrag(), girokonto.getKontostand().getBetrag(), 1);
        assertEquals(girokonto2.getDispo().getBetrag(), girokonto.getDispo().getBetrag(),1);
    }

    /**
     * Exception
     * Wirft eine Exception bei Währung null
     */
    @Test
    public void nullAlsWaehrung() {
        assertThrows(NullPointerException.class, () -> {
            girokonto.waehrungswechsel(null);
        });
    }

    /**
     * Normal Case
     * Wechsel von Lew in Franc
     * d.h. nicht Euro
     */
    @Test
    public void lewInFranc() {
        Geldbetrag kontostandLew = new Geldbetrag(2910,Waehrung.LEW);
        girokonto.einzahlen(kontostandLew);
        girokonto.waehrungswechsel(Waehrung.FRANC);

        girokonto2 = new Girokonto();
        Geldbetrag kontostandFranc = new Geldbetrag(736639.18, Waehrung.FRANC);
        Geldbetrag dispo = new Geldbetrag(247550, Waehrung.FRANC);
        girokonto2.einzahlen(kontostandFranc);
        girokonto2.setDispo(dispo);

        assertEquals(girokonto2.getKontostand().getBetrag(), girokonto.getKontostand().getBetrag(), 1);
        assertEquals(girokonto2.getDispo().getBetrag(), girokonto.getDispo().getBetrag(),1);
    }

    /*
    - betrag null
    - betrag negativ
    - überschreitung mit dispo
     */
}
