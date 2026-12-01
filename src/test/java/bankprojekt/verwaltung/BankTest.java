package bankprojekt.verwaltung;

import bankprojekt.basisdaten.*;
import bankprojekt.exceptions.GesperrtException;
import bankprojekt.fabriken.Kontofabrik;
import bankprojekt.fabriken.Mockkontofabrik;
import bankprojekt.nuetzliches.KontonummerNotFoundException;
import bankprojekt.verwaltung.Bank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;


public class BankTest {
    Bank bank;
    Mockkontofabrik mkf;
    Konto kontoAkzeptiert1;
    Konto kontoAkzeptiert2;
    Konto kontoGesperrt;
    Konto kontoArm;
    Konto sparbuch;

    @BeforeEach
    public void setUp() throws KontonummerNotFoundException, GesperrtException {
        bank = new Bank(100_900_00);
        mkf = new Mockkontofabrik();
        Kunde mockKunde = new Kunde();

        kontoAkzeptiert1 = bank.getKonto(bank.kontoErstellen(mkf, mockKunde));
        when(kontoAkzeptiert1.getInhaber()).
                thenReturn(new Kunde("Anna", "Apfel", "Anderstraße 1", LocalDate.parse("2001-01-01")));
        // when(kontoAkzeptiert1.ueberweisungAbsenden(new Geldbetrag(1000), "Apfel", 2L, 100_900_00, "Fernseher"))
          //      .thenReturn(true);
        when(kontoAkzeptiert1.getKontonummer()).thenReturn(1L);
        when(kontoAkzeptiert1.getKontostand()).thenReturn(new Geldbetrag(5000.00));

        kontoAkzeptiert2 = bank.getKonto(bank.kontoErstellen(mkf, mockKunde));
        when(kontoAkzeptiert2.getInhaber()).
                thenReturn(new Kunde("Peter", "Pasta", "Primstraße 3", LocalDate.parse("1993-03-03")));
    }



    /**
     * prüft, ob die Methode geldUberweisen erfolgreich erfolgen kann
     *
     * verifiziert, dass die Methoden von UeberweisungsfähigesKonto geldUeberweisen() und ueberweisungEmpfangen() beide einmal ausgeführt wurden
     * und jeweils derselbe Geldbetrag übergeben wurde
     *
     * @throws GesperrtException wenn das Konto gesperrt ist
     */

    @Test
    void testGeldUeberweisenErfolgreich() throws GesperrtException
    {
        /*
        kontoAkzeptiert1 = (Girokonto) kontoAkzeptiert1;
        kontoAkzeptiert2 = (Girokonto) kontoAkzeptiert2;

        boolean ergebnis =
                bank.geldUeberweisen(1L, 2L, new Geldbetrag(1000), "Fernseher");
        assertTrue(ergebnis);

         */

        /*
       __________Verifizierung__________
       Genau eine Überweisung absenden.
       Genau eine Überweisung empfangen.
       Richtige Beträge werden übergeben/empfangen.

     */
            /*


        ArgumentCaptor<Geldbetrag> geldbetragCaptor = ArgumentCaptor.forClass(Geldbetrag.class);

        // Genau eine Überweisung absenden
        verify(sender, times(1)).
                ueberweisungAbsenden(new Geldbetrag(1000), "Apfel", 2L, 100_900_00, "Fernseher");

        // Richtiger Betrag wurde übergeben
        Geldbetrag geldbetrag = geldbetragCaptor.getValue();
        assertEquals(new Geldbetrag(1000), geldbetrag);

        // Genau eine Überweisung empfangen
        verify(empfaenger, times(1)).
            ueberweisungEmpfangen(new Geldbetrag(1000), "Apfel", 1L, 100_900_00, "Fernseher");

        verify(sender, times(0)).abheben(any(Geldbetrag.class));

             */
    }



    /**
     * prüft, ob die Methode geldUeberweisen bei zu kleiner Kontonummer des Senders eine Exception wirft
     */
    @Test
    void testGeldUeberweisenException() throws IllegalArgumentException {
        Konto m3 = mock();
        when(m3.getKontonummer()).thenReturn(-1L);

        assertThrows(IllegalArgumentException.class,
                () -> bank.geldUeberweisen(m3.getKontonummer(),1,new Geldbetrag(1000), "1000"));

        verifyNoInteractions(kontoAkzeptiert1);
    }

    /**
     * prüft, ob die Methode getKontostand erfolgreich erfolgen kann
     * verifiziert, dass von der Klasse Konto getKontostand genau einmal aufgerufen wurde
     */
    @Test
    void testGetKontostandErfolgreich() throws KontonummerNotFoundException {


        Geldbetrag ergebnis = bank.getKontostand(kontoAkzeptiert1.getKontonummer());
        Geldbetrag erwartung = new Geldbetrag(5000.00);
        assertEquals(erwartung, ergebnis);

        // nicht nötig, wie die Bank den Kontostand erhält, ist egal, muss nicht über die unten aufgelistete Methode erfolgen
        // verify(m1, times(1)).getKontostand();
    }


    /**
     * prüft, ob die Methode getKontostand das Konto nicht findet
     * und einen Geldbetrag mit der Summe 0 zurückgibt
     */
    @Test
    void testGetKontostandNummerNichtGefunden() throws KontonummerNotFoundException {
        assertThrows(KontonummerNotFoundException.class, () -> bank.getKontostand(5L));
    }

    /**
     * prüft, ob die Methode geldUeberweisen bei zu kleiner Kontonummer des Senders eine Exception wirft
     */
    @Test
    void testGetKontoStandException() {
             assertThrows(IllegalArgumentException.class,
                () -> bank.getKontostand(-1L));
    }

    /**
     * prüft, ob die Methode eine Exception wirft, wenn nicht genug Geld auf dem Senderkonto vorhanden ist
     */
    void testGeldUeberweisenExceptionKeinGeld() throws GesperrtException {
        UeberweisungsfaehigesKonto sender = (UeberweisungsfaehigesKonto)kontoAkzeptiert1;
        UeberweisungsfaehigesKonto empfaenger = (UeberweisungsfaehigesKonto)kontoAkzeptiert2;

        when(sender.getInhaber()).
                thenReturn(new Kunde("Anna", "Apfel", "Anderstraße 1", LocalDate.parse("2001-01-01")));
        when(empfaenger.getInhaber()).
                thenReturn(new Kunde("Peter", "Pasta", "Primstraße 3", LocalDate.parse("1993-03-03")));

        when(sender.ueberweisungAbsenden(new Geldbetrag(2000), "Apfel", 2L, 100_900_00, "Fernseher"))
                .thenThrow(IllegalArgumentException.class);

        assertThrows(IllegalArgumentException.class, () ->
                bank.geldUeberweisen(sender.getKontonummer(), empfaenger.getKontonummer(), new Geldbetrag(1000), "Fernseher"));

        verifyNoInteractions(empfaenger);
    }


}
