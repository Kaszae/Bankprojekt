package generisch;

/**
 * Probe für Exceptions, die keinen Verursacher haben
 */
public class FehlerNiedrigsterEbene implements Probe<Exception> {
	/**
	 * default-Konstruktor
	 */
	public FehlerNiedrigsterEbene(){}
	@Override
	public boolean isOk(Exception pruefobjekt) {
		return pruefobjekt.getCause() == null;
	}
}
