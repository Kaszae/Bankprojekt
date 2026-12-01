package bankprojekt.basisdaten;

import org.decimal4j.util.DoubleRounder;

import java.io.Serializable;
import java.util.Objects;

/**
 * Ein Geldbetrag mit Währung
 */
public class Geldbetrag implements Comparable<Geldbetrag>, Serializable {
	/**
	 * 0 €
	 */
	public static final Geldbetrag NULL_EURO = new Geldbetrag(0);

	/**
	 * Betrag in der in waehrung angegebenen Währung
	 */
	private final double betrag;

	/**
	 * Waehrung des Betrages
	 */
	private final Waehrung waehrung;

	
	/**
	 * erstellt einen Geldbetrag in der Währung Euro
	 * @param betrag Betrag in €
	 * @throws IllegalArgumentException wenn betrag unendlich oder NaN ist
	 */
	public Geldbetrag(double betrag)
	{
		if(!Double.isFinite(betrag))
			throw new IllegalArgumentException();
		this.betrag = betrag;
		waehrung = Waehrung.EURO;
	}

	/**
	 * erstellt einen Geldbetrag in der gegebenen Währung
	 * @param betrag Betrag
	 * @param waehrung Waehrung
	 * @throws IllegalArgumentException wenn betrag unendlich oder NaN ist
	 */
	public Geldbetrag(double betrag, Waehrung waehrung)
	{
		if (waehrung == null) throw new IllegalArgumentException("Währung darf nicht null sein");
		if(!Double.isFinite(betrag))
			throw new IllegalArgumentException();
		this.betrag = betrag;
		this.waehrung = waehrung;
	}

	/**
	 * Betrag von this
	 * @return Betrag in der Währung von this
	 */
	public double getBetrag() {
		return betrag;
	}

	/**
	 * Währung von this
	 * @return Währung
	 */
	public Waehrung getWaehrung() {
		return waehrung;
	}

	/**
	 * prüft, ob this einen negativen Betrag darstellt
	 * @return true, wenn this negativ ist
	 */
	public boolean isNegativ()
	{
		return this.betrag < 0;
	}
	
	/**
	 * rechnet this + summand
	 * rechnet bei unterschiedlichen Währungen den Summanden in die gegebene Währung
	 * @param summand zu addierender Betrag
	 * @return this + summand in der Währung von this
	 * @throws IllegalArgumentException wenn summand null ist
	 */
	public Geldbetrag plus(Geldbetrag summand)
	{
		if(summand == null)
			throw new IllegalArgumentException();

		if (betrag == 0)
			return new Geldbetrag(summand.getBetrag(), summand.getWaehrung());

		double wert;
		if(!this.waehrung.equals(summand.waehrung)) {
			wert = this.betrag + summand.umrechnen(this.waehrung).getBetrag();
		}
		else {
			wert = this.betrag + summand.betrag;
		}

		return new Geldbetrag(wert, this.waehrung);
	}
	
	/**
	 * rechnet this - subtrahend
	 * rechnet bei unterschiedlichen Währungen den Subtrahenden in die gegebene Währung
	 * @param subtrahend abzuziehender Betrag
	 * @return this - subtrahend in der Währung von this
	 * @throws IllegalArgumentException wenn subtrahend null ist
	 */
	public Geldbetrag minus(Geldbetrag subtrahend) {
		if (subtrahend == null)
			throw new IllegalArgumentException();

		if (betrag == 0)
			return new Geldbetrag(-subtrahend.getBetrag(), subtrahend.getWaehrung());

		double wert;
		if (!this.waehrung.equals(subtrahend.waehrung)) {
			// Subtrahend in die Währung von this umrechnen
			wert = this.betrag - subtrahend.umrechnen(this.waehrung).getBetrag();
		} else {
			wert = this.betrag - subtrahend.betrag;
		}

		return new Geldbetrag(wert, this.waehrung);
	}

	/**
	 * multipliziert this mit faktor
	 * @param faktor Faktor der Multiplikation
	 * @return das faktor-Fache von this
	 * @throws IllegalArgumentException wenn faktor nicht finit ist
	 */
	public Geldbetrag mal(double faktor)
	{
		if(!Double.isFinite(faktor))
			throw new IllegalArgumentException();
		return new Geldbetrag(this.betrag * faktor);
	}

	/**
	 * passt den Wert des Geldbetrages zur Zielwährung an
	 * @param zielwaehrung Zielwährung
	 * @return Geldbetrag
	 * throw IllegalArgumentException wenn der Währung null ist
	 */
	public Geldbetrag umrechnen(Waehrung zielwaehrung)
	throws IllegalArgumentException
	{
		if(zielwaehrung == null) throw new IllegalArgumentException();
		if(this.waehrung != zielwaehrung)
			return
					new Geldbetrag(
							DoubleRounder.round(
							betrag
								/ waehrung.getUmrechnungskurs()
								* zielwaehrung.getUmrechnungskurs()
							, 2)
					, zielwaehrung);
		else return this;
	}

	/**
	 * vergleicht die Beträge in der Währung EURO
	 * @param o das zu vergleichende Objekt
	 * @return -1: Falls this kleiner ist als o
	 * 			0: Falls beide Beträge gleich sind
	 * 			1: Falls this größer ist als o
	 */
	@Override
	public int compareTo(Geldbetrag o)
	{
		return Double.compare(
				this.umrechnen(Waehrung.EURO).getBetrag(),
				o.umrechnen(Waehrung.EURO).getBetrag()
		);
	}

	@Override
	public boolean equals(Object o)
	{
		if(!(o instanceof Geldbetrag)) return false;
		if(o == this) return true;
		return this.umrechnen(Waehrung.EURO).compareTo(((Geldbetrag) o).umrechnen(Waehrung.EURO)) == 0;
	}

	@Override
	public int hashCode() {
		if (this.waehrung.compareTo(Waehrung.EURO) != 0) {
			return Objects.hash(this.umrechnen(Waehrung.EURO).getBetrag());
		}
		return Objects.hash(this.getBetrag());
	}
	
	@Override
	public String toString()
	{
		return String.format("%,.2f " + waehrung.getKuerzel(), this.getBetrag());
	}
}
