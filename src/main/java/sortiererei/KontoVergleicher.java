package sortiererei;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Konto;

/**
* ein Vergleicher für zwei Konten
* @param <T> der Typ der zu vergleichenden Konten
*/
public class KontoVergleicher<T extends Konto> implements Vergleicher<T> {

	@Override
	public int vergleichen(T a, T b) {
		Geldbetrag standA = a.getKontostand();
		Geldbetrag standB = b.getKontostand();
		if(standA.compareTo(standB) > 0)
			return 1;
		else if(standA.compareTo(standB) < 0)
			return -1;
		else
			return 0;
	}
}
