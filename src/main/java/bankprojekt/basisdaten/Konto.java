package bankprojekt.basisdaten;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.concurrent.locks.ReentrantLock;

import bankprojekt.exceptions.GesperrtException;
import bankprojekt.exceptions.UngueltigeKontonummerException;
import javafx.beans.property.*;

/**
 * stellt ein allgemeines Bank-Konto dar
 */
public abstract class Konto implements Comparable<Konto>, Serializable
{
	/**
	 * die Kontonummer
	 */
	private final long nummer;
	
	/**
	 * Wenn das Konto gesperrt ist (gesperrt = true), können keine Aktionen daran mehr vorgenommen werden,
	 * die zum Schaden des Kontoinhabers wären (abheben, Inhaberwechsel)
	 */
	private BooleanProperty gesperrt;
	
	/** 
	 * der Kontoinhaber
	 */
	private Kunde inhaber;

	/**
	 * der aktuelle Kontostand
	 */
	private ObjectProperty<Geldbetrag> kontostand;

	/**
	 * Wenn der Kontostand positiv ist (positiv = true), andernfalls (positiv = false)
	 */
	private BooleanProperty positiv;

	private final ReentrantLock kontostandSperrung = new ReentrantLock();

	/**
	 * Setzt die beiden Eigenschaften kontoinhaber und kontonummer auf die angegebenen Werte,
	 * der anfängliche Kontostand wird auf 0 gesetzt.
	 *
	 * @param inhaber der Inhaber
	 * @param kontonummer die gewünschte Kontonummer
	 * @throws IllegalArgumentException wenn der inhaber null ist 
	 * @throws UngueltigeKontonummerException wenn kontonummer ungültig ist
	 */
	public Konto(Kunde inhaber, long kontonummer) {
		if(inhaber == null)
			throw new IllegalArgumentException("Inhaber darf nicht null sein!");
		if(kontonummer < 0 || kontonummer > 9_999_999_999L)
			throw new UngueltigeKontonummerException();
		this.inhaber = inhaber;
		this.nummer = kontonummer;
		this.kontostand = new ReadOnlyObjectWrapper<>(Geldbetrag.NULL_EURO);
		this.gesperrt = new SimpleBooleanProperty();
		this.positiv = new SimpleBooleanProperty();
	}
	
	/**
	 * setzt alle Eigenschaften des Kontos auf Standardwerte
	 */
	public Konto() {
		this.inhaber = Kunde.MUSTERMANN;
		this.nummer = 1234567;
		this.kontostand = new ReadOnlyObjectWrapper<>(Geldbetrag.NULL_EURO);
		this.gesperrt = new SimpleBooleanProperty();
		this.positiv = new SimpleBooleanProperty();
	}
	
	/**
	 * liefert die Kontonummer zurück
	 * @return   Kontonummer
	 */
	public long getKontonummer() {
		return nummer;
	}

	/**
	 * liefert zurück, ob das Konto gesperrt ist oder nicht
	 * @return true, wenn das Konto gesperrt ist
	 */
	public boolean isGesperrt() {
		return gesperrt.get();
	}

	public BooleanProperty gesperrtProperty() {
		return gesperrt;
	}

	/**
	 * liefert zurück, ob das der Kontostand positiv oder negativ ist
	 * @return true, wenn der Kontostand positiv ist
	 */
	public boolean isPositiv() {
		return positiv.get();
	}

	public BooleanProperty positivProperty() {
		return positiv;
	}

	/**
	 * liefert den Kontoinhaber zurück
	 * @return der Inhaber
	 */
	public Kunde getInhaber() {
		return this.inhaber;
	}
	
	/**
	 * setzt den Kontoinhaber
	 * @param kinh neuer Kontoinhaber
	 * @throws GesperrtException wenn das Konto gesperrt ist
	 * @throws IllegalArgumentException wenn kinh null ist
	 */
	public void setInhaber(Kunde kinh) throws GesperrtException{
		if (kinh == null)
			throw new IllegalArgumentException("Der Inhaber darf nicht null sein!");
		if(this.isGesperrt())
			throw new GesperrtException(this.nummer);        
		this.inhaber = kinh;

	}
	
	/**
	 * liefert den aktuellen Kontostand
	 * @return   Kontostand
	 */
	public Geldbetrag getKontostand() {
		return kontostand.get();
	}
	
	/**
	 * setzt den aktuellen Kontostand
	 * @param kontostand neuer Kontostand, darf nicht null sein
	 */
	protected void setKontostand(Geldbetrag kontostand) {
		if(kontostand != null) {
			this.kontostand.set(kontostand);
			positiv.set(!kontostand.isNegativ());
		}
	}

	public ObjectProperty<Geldbetrag> kontostandProperty() {
		return kontostand;
	}

	protected ReentrantLock getKontostandSperrung() {
		return kontostandSperrung;
	}
	
	/**
	 * liefert eine String-Ausgabe, wenn das Konto gesperrt ist
	 * @return "GESPERRT", wenn das Konto gesperrt ist, ansonsten ""
	 */
	public String getGesperrtText()
	{
		if (this.isGesperrt())
			return "GESPERRT";
		else
			return "";
	}
	
	/**
	 * liefert die ordentlich formatierte Kontonummer
	 * @return auf 10 Stellen formatierte Kontonummer
	 */
	public String getKontonummerFormatiert()
	{
		return String.format("%10d", this.nummer);
	}
	
	/**
	 * Deutsche IBAN aus der eigenen Kontonummer und der BLZ
	 * @param blz höchstens 8-stellige Bankleitzahl
	 * @return deutsche IBAN, "", wenn blz zu groß oder negativ ist
	 */
	public String getIban(long blz)
	{
		if(blz > 99999999L || blz < 0)
			return "";
		String zusammen = String.format("%08d", blz) 
							+ String.format("%010d", this.nummer) 
							+ "131400";
		BigInteger alsZahl = new BigInteger(zusammen);
		BigInteger rest = alsZahl.remainder(new BigInteger("97"));
		int pruefziffern = 98 - rest.intValue();
		String iban = String.format("DE%02d%08d%010d", 
								pruefziffern, blz, this.nummer);
		return iban;
	}


	/**
	 * Erhöht den Kontostand um den eingezahlten Betrag.
	 *
	 * @param betrag double
	 * @throws IllegalArgumentException wenn der betrag negativ oder null ist 
	 */
	public void einzahlen(Geldbetrag betrag) {
		if (betrag == null || betrag.isNegativ()) {
			throw new IllegalArgumentException("Falscher Betrag");
		}
		setKontostand(getKontostand().plus(betrag));
	}

	/**
	 * Mit dieser Methode wird der geforderte Betrag vom Konto abgehoben, wenn es nicht gesperrt ist
	 * und die speziellen Abheberegeln des jeweiligen Kontotyps die Abhebung erlauben
	 *
	 * @param betrag abzuhebender Betrag
	 * @throws GesperrtException wenn das Konto gesperrt ist
	 * @throws IllegalArgumentException wenn der betrag negativ oder null ist 
	 * @return true, wenn die Abhebung geklappt hat, 
	 * 		   false, wenn sie abgelehnt wurde
	 */
	public boolean abheben(Geldbetrag betrag) throws GesperrtException, IllegalArgumentException {
		if (this.gesperrt.get()) throw new GesperrtException(nummer);
		if (betrag == null || betrag.isNegativ()) throw new IllegalArgumentException();
		if (!pruefeWeiteres(betrag)) return false;
		setKontostand(kontostand.get().minus(betrag));
		setKontoeigenschaften(betrag);
		return true;
	}

	///  Note: UML und Frage im Verzeichnis main

	/**
	 * prüft das Konto nach weiteren Abhebekriterien
	 * @param betrag abzuhebender Betrag
	 * @return 	true, wenn die Prüfung erfolgreich war
	 * 			false, wenn die Prüfung erfolglos war
	 */
	protected abstract boolean pruefeWeiteres(Geldbetrag betrag);

	/**
	 * aktualisiert weitere Eigenschaften im Konto
	 */
	protected abstract void setKontoeigenschaften(Geldbetrag betrag);
	
	/**
	 * sperrt das Konto, Aktionen zum Schaden des Benutzers sind nicht mehr möglich.
	 */
	public void sperren() {
		this.gesperrt.set(true);
	}

	/**
	 * entsperrt das Konto, alle Kontoaktionen sind wieder möglich.
	 */
	public void entsperren() {
		this.gesperrt.set(false);
	}

	/**
	 * führt einen Wechsel der Währung durch
	 * @param neu die Währung in die der Geldbetrag wechseln soll
	 */
	public void waehrungswechsel(Waehrung neu) {
		if (neu == null) throw new NullPointerException();
		kontostand.set(kontostand.get().umrechnen(neu));
	}

	@Override
	public String toString() {
		String ausgabe;
		ausgabe = "Kontonummer: " + this.getKontonummerFormatiert()
				+ System.getProperty("line.separator");
		ausgabe += "Inhaber: " + this.inhaber+System.lineSeparator();
		ausgabe += "Aktueller Kontostand: " + getKontostand() + " ";
		ausgabe += this.getGesperrtText();
		return ausgabe;
	}

	/**
	 * Pfuii igitt
	 */
	public void ausgebenAufDerKonsole() {
		System.out.println(this);
	}

	/**
	 * Vergleich von this mit other; Zwei Konten gelten als gleich,
	 * wenn sie die gleiche Kontonummer haben
	 * @param other das Vergleichskonto
	 * @return true, wenn beide Konten die gleiche Nummer haben
	 */
	@Override
	public boolean equals(Object other)
	{
		if(this == other)
			return true;
		if(other == null)
			return false;
		if(this.getClass() != other.getClass())
			return false;
		if(this.nummer == ((Konto)other).nummer)
			return true;
		else
			return false;
	}
	
	@Override
	public int hashCode()
	{
		return 31 + (int) (this.nummer ^ (this.nummer >>> 32));
	}
	
	@Override
	public int compareTo(Konto anderes) {
		if(this.nummer < anderes.nummer)			return -17;
		if(this.nummer > anderes.nummer)
			return 61243;
		else
			return 0;
	}
}
