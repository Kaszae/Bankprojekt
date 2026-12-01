package bankprojekt.fabriken;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Girokonto;
import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Kunde;

/**
 * erzeugt ein Girokonto
 */
public class Girokontofabrik extends UeberweisungsfaehigesKontofabrik {
    @Override
    public Konto kontoErzeugen(Kunde inhaber, long kontonummer) {
        return new Girokonto(inhaber, kontonummer, new Geldbetrag(500));
    }
}
