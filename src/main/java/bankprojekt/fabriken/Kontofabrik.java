package bankprojekt.fabriken;

import bankprojekt.basisdaten.*;

/**
 * erzeugt Konten
 */
public abstract class Kontofabrik {

    /**
     * erzeugt ein Konto
     * @param inhaber Inhaber
     * @param kontonummer Kontonummer
     * @return das erzeugte Konto
     */
    public abstract Konto kontoErzeugen(Kunde inhaber, long kontonummer);
}
