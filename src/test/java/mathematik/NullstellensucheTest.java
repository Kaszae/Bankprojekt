package mathematik;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class NullstellensucheTest {
    @Test
    void testF() {
        double ergebnis = Nullstellensuche.getNullstelle(x -> x * x - 25, 0, 10);
        assertEquals(5, ergebnis, 0.01);
    }

    @Test
    void testG() {
        double ergebnis = Nullstellensuche.getNullstelle(x -> Math.exp(3 * x) - 7, 0, 10);
        assertEquals(Math.log(7) / 3, ergebnis, 0.01);
    }
    @Test
    void testH() {
        double ergebnis = Nullstellensuche.getNullstelle(x -> Math.sin(x * x) - 0.5, 0.7, 0.75); // Intervall von ChatGPT bestimmt
        System.out.println(ergebnis);
        // assertEquals(0, ergebnis.applyAsDouble())
    }
    @Test
    void testKeineNullstelle() {
        assertThrows(IllegalArgumentException.class, () ->
                Nullstellensuche.getNullstelle(x -> x * x + 1, 0, 10));
    }
}
