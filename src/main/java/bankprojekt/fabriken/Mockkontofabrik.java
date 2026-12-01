package bankprojekt.fabriken;

import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Kunde;
import org.mockito.Mockito;


/**
 * erzeugt ein Mock-Objekt
 */
public class Mockkontofabrik extends Kontofabrik
{
    @Override
    public Konto kontoErzeugen(Kunde inhaber, long kontonummer) {
        return Mockito.mock();
    }

}
