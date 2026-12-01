package bankprojekt.aktienhandel;

import bankprojekt.basisdaten.Geldbetrag;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * testet die Klasse Aktienkonto, die Depot-Beobachter werden dabei durch Mocks ersetzt
 */
public class AktienkontoTest {
    Aktienkonto konto;

    DepotBeobachter beobachter1;
    DepotBeobachter beobachter2;

    /**
     * Aktien werden nur einmal angelegt, da jede WKN nur einmal existieren darf
     */
    @BeforeAll
    static void aktienAnlegen() {
        new Aktie("A1EWWW", new Geldbetrag(164.75));  // Adidas
        new Aktie("514000", new Geldbetrag(32.81));   // Deutsche Bank
    }

    /**
     * legt vor jedem Test ein neues Aktienkonto mit 1.000.000 Euro Guthaben
     * und zwei gemockte Depot-Beobachter an
     */
    @BeforeEach
    void setUp() {
        konto = new Aktienkonto();
        konto.einzahlen(new Geldbetrag(1_000_000));

        beobachter1 = mock();
        beobachter2 = mock();
    }

    /**
     * prüft, ob alle angemeldeten Beobachter nach einem Kauf benachrichtigt werden
     */
    @Test
    void testBeobachterAnmeldenErfolgreich() throws ExecutionException, InterruptedException {
        konto.anmelden(beobachter1);
        konto.anmelden(beobachter2);

        konto.kaufauftrag("A1EWWW", 1, new Geldbetrag(100_000)).get();

        verify(beobachter1, times(1)).aktualisieren();
        verify(beobachter2, times(1)).aktualisieren();
    }

    /**
     * prüft, ob anmelden() bei null eine NullPointerException wirft
     */
    @Test
    void testBeobachterAnmeldenNullUebergeben() {
        assertThrows(NullPointerException.class, () ->
                konto.anmelden(null));
    }

    /**
     * prüft, ob ein abgemeldeter Beobachter nach einem Kauf nicht mehr benachrichtigt wird
     */
    @Test
    void testBeobachterAbmeldenErfolgreich() throws ExecutionException, InterruptedException {
        konto.anmelden(beobachter1);
        konto.abmelden(beobachter1);

        konto.kaufauftrag("A1EWWW", 1, new Geldbetrag(100_000)).get();

        verify(beobachter1, never()).aktualisieren();
    }

    /**
     * prüft, ob abmelden() bei null eine NullPointerException wirft
     */
    @Test
    void testBeobachterAbmeldenNullUebergeben() {
        assertThrows(NullPointerException.class, () ->
                konto.abmelden(null));
    }

    /**
     * prüft, ob ein Kaufauftrag unter dem Höchstpreis ausgeführt wird
     * und der angemeldete Beobachter genau einmal benachrichtigt wird
     * @throws ExecutionException wenn der Kaufauftrag mit einer Exception endet
     * @throws InterruptedException wenn das Warten auf den Kaufauftrag unterbrochen wird
     */
    @Test
    void testKaufauftragErfolgreich() throws ExecutionException, InterruptedException {
        konto.anmelden(beobachter1);
        Future<Geldbetrag> f = konto.kaufauftrag("A1EWWW", 1, new Geldbetrag(100_000));
        f.get();

        verify(beobachter1, times(1)).aktualisieren();
    }

    /**
     * prüft, ob nach einem Kauf auch der Verkauf ausgeführt wird
     * und der Beobachter bei beiden Vorgängen benachrichtigt wird
     * @throws InterruptedException wenn das Warten auf einen Auftrag unterbrochen wird
     * @throws ExecutionException wenn ein Auftrag mit einer Exception endet
     */
    @Test
    void testVerkaufauftragErfolgreich() throws InterruptedException, ExecutionException {
        konto.anmelden(beobachter1);
        Future<Geldbetrag> f1 = konto.kaufauftrag("514000", 1, new Geldbetrag(100_000));
        f1.get();
        Future<Geldbetrag> f2 = konto.verkaufauftrag("514000", new Geldbetrag(0));
        f2.get();

        verify(beobachter1, times(2)).aktualisieren();
    }
}
