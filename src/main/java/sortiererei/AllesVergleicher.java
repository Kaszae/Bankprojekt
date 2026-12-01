package sortiererei;

/**
 * vergleicht Objekte anhand ihrer String-Darstellung
 */
//kein <T> statt Object, da es sonst di Vergleichsmöglichkeiten einschränkt. Hier kann es verschiedene Klassen vergleichen
public class AllesVergleicher implements Vergleicher<Object> {
	/**
	 * default-Konstruktor
	 */
	public AllesVergleicher(){}

	@Override
	public int vergleichen(Object a, Object b) {
		return a.toString().compareToIgnoreCase(b.toString());
	}
}
