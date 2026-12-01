package bankprojekt.verwaltung;

import bankprojekt.basisdaten.*;
import bankprojekt.exceptions.GesperrtException;
import bankprojekt.fabriken.Kontofabrik;
import bankprojekt.nuetzliches.KontonummerNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * testet die Klasse Bank, die Konten werden dabei durch Mocks ersetzt
 */
public class BankTest {
    private static final long BLZ = 100_900_00;

    Bank bank;
    UeberweisungsfaehigesKonto sender;
    UeberweisungsfaehigesKonto empfaenger;

    /**
     * Fabrik, die statt echter Konten Mocks von überweisungsfähigen Konten erzeugt
     */
    Kontofabrik mockFabrik = new Kontofabrik() {
        @Override
        public Konto kontoErzeugen(Kunde inhaber, long kontonummer) {
            return mock(UeberweisungsfaehigesKonto.class);
        }
    };

    /**
     * legt vor jedem Test eine Bank mit zwei gemockten Konten an:
     * Sender (Nr. 1, Anna Apfel, 5000 Euro) und Empfänger (Nr. 2, Peter Pasta)
     * @throws KontonummerNotFoundException wenn ein angelegtes Konto nicht gefunden wird
     */
    @BeforeEach
    public void setUp() throws KontonummerNotFoundException {
        bank = new Bank(BLZ);

        sender = (UeberweisungsfaehigesKonto) bank.getKonto(bank.kontoErstellen(mockFabrik, new Kunde()));
        when(sender.getKontonummer()).thenReturn(1L);
        when(sender.getInhaber()).
                thenReturn(new Kunde("Anna", "Apfel", "Anderstraße 1", LocalDate.parse("2001-01-01")));
        when(sender.getKontostand()).thenReturn(new Geldbetrag(5000.00));

        empfaenger = (UeberweisungsfaehigesKonto) bank.getKonto(bank.kontoErstellen(mockFabrik, new Kunde()));
        when(empfaenger.getKontonummer()).thenReturn(2L);
        when(empfaenger.getInhaber()).
                thenReturn(new Kunde("Peter", "Pasta", "Primstraße 3", LocalDate.parse("1993-03-03")));
    }

    /**
     * prüft, ob geldUeberweisen erfolgreich ist
     * und verifiziert, dass ueberweisungAbsenden() und ueberweisungEmpfangen() genau einmal
     * mit demselben Geldbetrag aufgerufen wurden und nichts abgehoben wurde
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @Test
    void testGeldUeberweisenErfolgreich() throws GesperrtException {
        Geldbetrag betrag = new Geldbetrag(1000);
        when(sender.ueberweisungAbsenden(any(Geldbetrag.class), anyString(), anyLong(), anyLong(), anyString()))
                .thenReturn(true);

        assertTrue(bank.geldUeberweisen(1L, 2L, betrag, "Fernseher"));

        ArgumentCaptor<Geldbetrag> abgesendet = ArgumentCaptor.forClass(Geldbetrag.class);
        ArgumentCaptor<Geldbetrag> empfangen = ArgumentCaptor.forClass(Geldbetrag.class);

        // genau eine Überweisung absenden
        verify(sender, times(1)).
                ueberweisungAbsenden(abgesendet.capture(), eq("Pasta, Peter"), eq(2L), eq(BLZ), eq("Fernseher"));
        // genau eine Überweisung empfangen
        verify(empfaenger, times(1)).
                ueberweisungEmpfangen(empfangen.capture(), eq("Apfel, Anna"), eq(1L), eq(BLZ), eq("Fernseher"));

        // richtige Beträge wurden übergeben
        assertEquals(betrag, abgesendet.getValue());
        assertEquals(betrag, empfangen.getValue());

        verify(sender, never()).abheben(any(Geldbetrag.class));
    }

    /**
     * prüft, ob geldUeberweisen false zurückgibt, wenn das Senderkonto die Überweisung ablehnt
     * (z. B. weil der Kontostand nicht ausreicht), und der Empfänger dann nichts erhält
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @Test
    void testGeldUeberweisenKontostandZuGering() throws GesperrtException {
        when(sender.ueberweisungAbsenden(any(Geldbetrag.class), anyString(), anyLong(), anyLong(), anyString()))
                .thenReturn(false);

        assertFalse(bank.geldUeberweisen(1L, 2L, new Geldbetrag(10_000), "Fernseher"));

        verify(empfaenger, never()).
                ueberweisungEmpfangen(any(Geldbetrag.class), anyString(), anyLong(), anyLong(), anyString());
    }

    /**
     * prüft, ob geldUeberweisen die GesperrtException des Senderkontos weitergibt
     * und der Empfänger nichts erhält
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @Test
    void testGeldUeberweisenSenderGesperrt() throws GesperrtException {
        when(sender.ueberweisungAbsenden(any(Geldbetrag.class), anyString(), anyLong(), anyLong(), anyString()))
                .thenThrow(new GesperrtException(1L));

        assertThrows(GesperrtException.class,
                () -> bank.geldUeberweisen(1L, 2L, new Geldbetrag(1000), "Fernseher"));

        verify(empfaenger, never()).
                ueberweisungEmpfangen(any(Geldbetrag.class), anyString(), anyLong(), anyLong(), anyString());
    }

    /**
     * prüft, ob geldUeberweisen bei negativer Kontonummer des Senders eine Exception wirft
     * und dabei kein Konto anfasst
     */
    @Test
    void testGeldUeberweisenNegativeKontonummer() {
        assertThrows(IllegalArgumentException.class,
                () -> bank.geldUeberweisen(-1L, 2L, new Geldbetrag(1000), "Fernseher"));

        verifyNoInteractions(sender, empfaenger);
    }

    /**
     * prüft, ob getKontostand den Kontostand des Kontos zurückgibt
     * @throws KontonummerNotFoundException wenn die Kontonummer nicht existiert
     */
    @Test
    void testGetKontostandErfolgreich() throws KontonummerNotFoundException {
        assertEquals(new Geldbetrag(5000.00), bank.getKontostand(1L));
    }

    /**
     * prüft, ob getKontostand bei einer unbekannten Kontonummer eine KontonummerNotFoundException wirft
     */
    @Test
    void testGetKontostandNummerNichtGefunden() {
        assertThrows(KontonummerNotFoundException.class, () -> bank.getKontostand(5L));
    }

    /**
     * prüft, ob getKontostand bei negativer Kontonummer eine IllegalArgumentException wirft
     */
    @Test
    void testGetKontostandNegativeKontonummer() {
        assertThrows(IllegalArgumentException.class, () -> bank.getKontostand(-1L));
    }
}
