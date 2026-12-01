package generisch;

import bankprojekt.basisdaten.*;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * testet die Klasse SortierteListe
 */
public class SortierteListeTest {
    SortierteListe<Kunde> liste;

    Kunde anna = new Kunde("Anna", "Müller", "hier", LocalDate.parse("1979-05-14"));
    Kunde berta = new Kunde("Berta", "Beerenbaum", "hier", LocalDate.parse("1980-03-15"));
    Kunde chris = new Kunde("Chris", "Tall", "hier", LocalDate.parse("1979-01-07"));
    Kunde anton = new Kunde("Anton", "Meier", "hier", LocalDate.parse("1982-10-23"));
    Kunde bert = new Kunde("Bert", "Chokowski", "hier", LocalDate.parse("1970-12-24"));
    Kunde doro = new Kunde("Doro", "Hubrich", "hier", LocalDate.parse("1976-07-13"));

    Kunde bob = new Kunde("Bob", "Müller", "hier", LocalDate.parse("1979-05-14"));
    Kunde john = new Kunde("John", "Beerenbaum", "hier", LocalDate.parse("1980-03-15"));

    /**
     * legt vor jedem Test eine Liste mit sechs Kunden an, die alles zulässt
     */
    @BeforeEach
    void setUp() {
        liste = new SortierteListe<>(new LaesstAllesZu());
        liste.add(anna);
        liste.add(berta);
        liste.add(chris);
        liste.add(anton);
        liste.add(bert);
        liste.add(doro);
    }

    /**
     * prüft, ob addAll alle neuen Kunden einfügt und die Liste
     * danach nach Nachname und Vorname sortiert ist
     */
    @Test
    void testAddAllErfolgreich() {
        liste.addAll(List.of(bob, john));

        List<Kunde> erwartung = List.of(berta, john, bert, doro, anton, anna, bob, chris);
        for (Kunde kunde : erwartung) {
            assertSame(kunde, liste.getSpitze());
        }
        assertThrows(LeerException.class, () -> liste.getSpitze());
    }

    /**
     * prüft, ob remove alle Elemente entfernt, die die Probe erfüllen,
     * auch wenn sie am Anfang der Liste stehen
     */
    @Test
    void testRemoveErfolgreich() {
        SortierteListe<String> namen = new SortierteListe<>(new LaesstAllesZu());
        namen.add("Berta");
        namen.add("Anton");
        namen.add("Chris");
        namen.add("Anna");
        namen.add("Doro");

        namen.remove(new FaengtAnMitAProbe());

        assertEquals("Berta", namen.getSpitze());
        assertEquals("Chris", namen.getSpitze());
        assertEquals("Doro", namen.getSpitze());
        assertThrows(LeerException.class, () -> namen.getSpitze());
    }

    /**
     * prüft, ob remove bei einer leeren Liste eine LeerException wirft
     */
    @Test
    void testRemoveLeereListe() {
        SortierteListe<String> leer = new SortierteListe<>(new LaesstAllesZu());
        assertThrows(LeerException.class, () -> leer.remove(new FaengtAnMitAProbe()));
    }
}
