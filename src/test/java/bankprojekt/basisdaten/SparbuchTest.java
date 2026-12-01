package bankprojekt.basisdaten;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Kunde;
import bankprojekt.basisdaten.Sparbuch;
import bankprojekt.exceptions.GesperrtException;
import bankprojekt.nuetzliches.Kalender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * testet die Methode abheben() der Klasse Sparbuch
 * inklusive der monatlichen Abhebegrenze von 2000 Euro
 */
public class SparbuchTest {
    Sparbuch sparbuch;
    Sparbuch sparbuch2;
    Geldbetrag geldbetrag;
    Kalender kalenderMock;

    /**
     * legt vor jedem Test zwei Sparbücher mit 4000 und 100 Euro an
     * sowie einen gemockten Kalender
     */
    @BeforeEach
    public void setUp() {
        sparbuch = new Sparbuch();
        sparbuch.einzahlen(new Geldbetrag(4000));

        sparbuch2 = new Sparbuch();
        sparbuch2.einzahlen(new Geldbetrag(100));

        kalenderMock = mock();
    }

    /**
     * überprüft, ob abheben() bei Betrag == null eine Exception wirft
     * @throws IllegalArgumentException wenn Geldbetrag null oder der Inhalt negativ ist
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @Test
    void nullAbhebenExceptionTest() throws GesperrtException {
        geldbetrag = null;
        assertThrows(IllegalArgumentException.class, () -> sparbuch.abheben(geldbetrag));
    }

    /**
     * überprüft, ob abheben() bei einem negativen Betrag eine Exception wirft
     * @throws IllegalArgumentException wenn Geldbetrag null oder der Inhalt negativ ist
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @Test
    void negativenBetragAbhebenExceptionTest() throws GesperrtException {
        geldbetrag = new Geldbetrag(-10);
        assertThrows(IllegalArgumentException.class, () -> sparbuch.abheben(geldbetrag));
    }

    /**
     * überprüft, ob abheben() bei einem gesperrten Konto eine Exception wirft
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @Test
    void kontoIstGesperrtAbhebenTest() throws GesperrtException {
        geldbetrag = new Geldbetrag(500);
        sparbuch.sperren();
        assertThrows(GesperrtException.class, () -> sparbuch.abheben(geldbetrag));
    }

    /**
     * prüft, ob die Methode abheben() false zurückgibt, wenn der Kontostand nicht ausreicht
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
   @Test
   void testKontostandZuGeringAbheben() throws GesperrtException {
        boolean ergebnis = sparbuch2.abheben(new Geldbetrag(1000));
        assertFalse(ergebnis);
   }

    /**
     * prüft, ob die Methode abheben() bei einer Abhebesumme über 2000 Euro im selben Monat false zurückgibt
     * und, dass das Geld nicht abgehoben wurde
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @Test
    void testBetragUeber2000ImSelbenMonatAbheben() throws GesperrtException {
        geldbetrag = new Geldbetrag(3000);
        assertFalse(sparbuch.abheben(geldbetrag));

        Geldbetrag ergebnis = sparbuch.getKontostand();
        Geldbetrag erwartung = new Geldbetrag(4000);
        assertEquals(erwartung, ergebnis);
    }

    /**
     * prüft, ob die Methode abheben() bei einer Abhebesumme über 2000 Euro nach einem Monat true zurückgibt
     * und, dass das Geld abgehoben wurde
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @Test
    void testBetragUeber2000NachEinemMonatAbheben() throws GesperrtException {
        when(kalenderMock.getHeutigesDatum()).
                thenReturn(LocalDate.of(2025, 11,10));

        Sparbuch sparbuch3 = new Sparbuch(new Kunde(), 3, kalenderMock);
        sparbuch3.einzahlen(new Geldbetrag(10_000));

        assertTrue(sparbuch3.abheben(new Geldbetrag(2000)));

        when(kalenderMock.getHeutigesDatum()).
                thenReturn(LocalDate.of(2025,12,1));
        assertTrue(sparbuch3.abheben(new Geldbetrag(1000)));

        verify(kalenderMock, times(3)).getHeutigesDatum();
    }

    /**
     * prüft, ob abheben() einen Betrag im selben Monat abheben kann
     * und, ob sich der Betrag im Konto geändert hat
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @Test
    void gueltigenBetragAbhebenTest() throws GesperrtException {
        assertTrue(sparbuch.abheben(new Geldbetrag(500)));

        Sparbuch erwartung = new Sparbuch();
        erwartung.einzahlen(new Geldbetrag(3500));

        assertEquals(
                erwartung.getKontostand(),
                sparbuch.getKontostand()
        );
    }

    /**
     * prüft, ob eine zweite Abhebung im selben Monat abgelehnt wird,
     * wenn beide zusammen über 2000 Euro liegen
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @Test
    void testZweiAbhebungenUeber2000ImSelbenMonat() throws GesperrtException {
        assertTrue(sparbuch.abheben(new Geldbetrag(2000)));
        assertFalse(sparbuch.abheben(new Geldbetrag(2000)));
    }
}
