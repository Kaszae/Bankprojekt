package bankprojekt.aktienhandel;

import bankprojekt.basisdaten.Geldbetrag;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static java.lang.Thread.sleep;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class AktienkontoTest {
    Aktienkonto konto;

    DepotBeobachter beobachter1;
    DepotBeobachter beobachter2;
    DepotBeobachter beobachter3;

    Aktie adidas;
    Aktie deutscheBank;
    Aktie sap;

    @BeforeEach
    void setUp() {
        konto = new Aktienkonto();
        konto.einzahlen(new Geldbetrag(1_000_000));

        beobachter1 = mock();
        beobachter2 = mock();
        beobachter3 = mock();

        // sap = new Aktie("716460", new Geldbetrag(210.50));
    }

    @Test
    void testBeobachterAnmeldenErfolgreich() {
        konto.anmelden(beobachter1);
    }

    @Test
    void testBeobachterAnmeldenNullUebergeben() {
        assertThrows(NullPointerException.class, () ->
                konto.anmelden(null));
    }

    @Test
    void testBeobachterAbmeldenErfolgreich() {
        konto.anmelden(beobachter1);
        konto.abmelden(beobachter1);
    }

    @Test
    void testBeobachterAbmeldenNullUebergeben() {
        assertThrows(NullPointerException.class, () ->
                konto.abmelden(null));
    }

    @Test
    void testKaufauftragErfolgreich() throws ExecutionException, InterruptedException {
        adidas = new Aktie("A1EWWW", new Geldbetrag(164.75));
        konto.anmelden(beobachter1);
        Future<Geldbetrag> f = konto.kaufauftrag("A1EWWW", 1, new Geldbetrag(100_000));
        f.get();

        verify(beobachter1, times(1)).aktualisieren();
    }

    @Test
    void testVerkaufauftragErfolgreich() throws InterruptedException, ExecutionException {
        deutscheBank = new Aktie("514000", new Geldbetrag(32.81));
        konto.anmelden(beobachter1);
        Future<Geldbetrag> f1 = konto.kaufauftrag("514000", 1, new Geldbetrag(100_000));
        f1.get();
        Future<Geldbetrag> f2 = konto.verkaufauftrag("514000", new Geldbetrag(0));
        f2.get();

        verify(beobachter1, times(2)).aktualisieren();
    }
}
