package mathematik;

import java.util.function.DoubleUnaryOperator;
import java.util.function.Function;

/**
 * Eine Klasse, die die Nullstelle von Funktionen berechnet
 */
public class Nullstellensuche {

    /*
    - Übergabe Funktion und zwei Grenzen als Lambdaausdruck
    - bis Intervall kleiner als 0.01 ist
    - statische Methode

    - was, wenn keine Nullstelle gegeben ist
     */

    /**
     * berechnet die Nullstelle einer Funktion bei zwei gegebenen Grenzen
     * @param funktion die Funktion
     * @param linkeGrenze die linke Grenze
     * @param rechteGrenze die rechte Grenze
     * @return die Nullstelle mit einer maximalen Abweichung von 0.01
     */
    public static double getNullstelle(DoubleUnaryOperator funktion, double linkeGrenze, double rechteGrenze) {
        // f(linkeGrenze) und f(rechteGrenze) berechnen
        double fl = funktion.applyAsDouble(linkeGrenze);
        double fr = funktion.applyAsDouble(rechteGrenze);

        // Nullstelle vorhanden prüfen, da fl und fr unterschiedliche Vorzeichen haben müssen
        if(fl * fr > 0)
            throw new IllegalArgumentException("Keine Nullstelle im Intervall vorhanden");

        // die Mitte der beiden Grenzen berechen
        double mitte = ((rechteGrenze - linkeGrenze) / 2) + linkeGrenze;

        double intervall = Math.abs(rechteGrenze - linkeGrenze);
        if(intervall <= 0.01) return mitte;
        else {
            double fm = funktion.applyAsDouble(mitte);
            if(fm == 0) return mitte; // mitte ist genau auf 0

            // rekursiver Aufruf
            else if(fm > 0) return getNullstelle(funktion, linkeGrenze, mitte);
            else return getNullstelle(funktion, mitte, rechteGrenze);
        }
    }
}
