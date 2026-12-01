package generisch;

import bankprojekt.basisdaten.*;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    void testAddAllErfolgreich() {
        List<Kunde> liste2 = new ArrayList<Kunde>();

        liste2.add(bob);
        liste2.add(john);

        liste.addAll(liste2);

        SortierteListe<Kunde> vergleich = new SortierteListe<>(new LaesstAllesZu());
        vergleich.add(anna);
        vergleich.add(berta);
        vergleich.add(chris);
        vergleich.add(anton);
        vergleich.add(bert);
        vergleich.add(doro);
        vergleich.add(bob);
        vergleich.add(john);

        // assertIterableEquals(vergleich, liste);
    }

    @Test
    void testRemoveErfolgreich() {
        SortierteListe<String> vergleich = new SortierteListe<>(new LaesstAllesZu());
        vergleich.add("berta");
        vergleich.add("chris");
        vergleich.add("anton");
        vergleich.add("bert");
        vergleich.add("doro");
        vergleich.add("bob");
        vergleich.add("john");

        /*
        SortierteListe<String> namen;
        namen = new SortierteListe<String>(null);
        while(liste != null) {
            namen.add(liste.getSpitze().getName());
        }


        assertEquals(vergleich , namen.remove(new FaengtAnMitAProbe()));

         */
    }
}
