package mathematik;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


/**
 * testet die Nullstellensuche an verschiedenen Funktionen
 */
public class NullstellensucheTest {
    /**
     * prüft die Nullstelle von f(x) = x² - 25 im Intervall [0, 10], erwartet wird 5
     */
    @Test
    void testF() {
        double ergebnis = Nullstellensuche.getNullstelle(x -> x * x - 25, 0, 10);
        assertEquals(5, ergebnis, 0.01);
    }

    /**
     * prüft die Nullstelle von g(x) = e^(3x) - 7 im Intervall [0, 10], erwartet wird ln(7) / 3
     */
    @Test
    void testG() {
        double ergebnis = Nullstellensuche.getNullstelle(x -> Math.exp(3 * x) - 7, 0, 10);
        assertEquals(Math.log(7) / 3, ergebnis, 0.01);
    }

    /**
     * prüft die Nullstelle von h(x) = sin(x²) - 0.5 im Intervall [0.7, 0.75], erwartet wird sqrt(pi / 6)
     */
    @Test
    void testH() {
        // im Intervall liegt die Nullstelle sqrt(pi / 6), denn sin(pi / 6) = 0.5
        double ergebnis = Nullstellensuche.getNullstelle(x -> Math.sin(x * x) - 0.5, 0.7, 0.75);
        assertEquals(Math.sqrt(Math.PI / 6), ergebnis, 0.01);
    }

    /**
     * prüft, ob bei einer Funktion ohne Nullstelle (x² + 1) eine IllegalArgumentException geworfen wird
     */
    @Test
    void testKeineNullstelle() {
        assertThrows(IllegalArgumentException.class, () ->
                Nullstellensuche.getNullstelle(x -> x * x + 1, 0, 10));
    }
}
