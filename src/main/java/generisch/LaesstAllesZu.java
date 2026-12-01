package generisch;

/**
 * eine Probe, die alle Elemente erlaubt
 */
public class LaesstAllesZu implements Probe<Object> {
	/**
	 * default-Konstruktor
	 */
	public LaesstAllesZu(){}
	@Override
	public boolean isOk(Object pruefobjekt) {
		return true;
	}

}
