package bankprojekt.basisdaten;

import java.io.Serializable;

/**
 * beinhaltet Währungen
 */
public enum Waehrung implements Serializable {
    /**
     * Euro
     */
    EURO("EUR", 1),

    /**
     * Bulgarien in BGN
     */
    LEW("BGN", 1.95583), // Bulgarien BGN

    /**
     * Komoren in KMF
     */
    FRANC("KMF", 495.1), // Komoren KMF

    /**
     * Dänemark in DKK
     */
    KRONE("DKK", 7.46038); // Dänemark DKK

    /**
     * das Kürzel des Landes
     */
    private String kuerzel;

    /**
     * der Umrechnugnskurs in Euro
     */
    private double umrechnungskursInEuro;

    Waehrung(String kuerzel, double umrechnungskurs) {
        this.kuerzel = kuerzel;
        this.umrechnungskursInEuro = umrechnungskurs;
    }

    public String getKuerzel() {
        return kuerzel;
    }

    /**
     * der Umrechnungskurs in den Euro
     * @return der Umrechnungskurs in Euro
     */
    public double getUmrechnungskurs() {
        return umrechnungskursInEuro;
    }

    @Override
    public String toString() {
        return kuerzel;
    }
}
