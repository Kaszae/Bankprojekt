package bankprojekt.basisdaten;

import bankprojekt.exceptions.GesperrtException;
import bankprojekt.exceptions.UngueltigeKontonummerException;

/**
 * Ein Girokonto, d.h. ein Konto mit einem Dispo und der Fähigkeit,
 * Überweisungen zu senden und zu empfangen.
 * Grundsätzlich sind Überweisungen und Abhebungen möglich bis
 * zu einem Kontostand von -this.dispo
 * @author Doro
 *
 */
public class Girokonto extends UeberweisungsfaehigesKonto{
	/**
	 * Wert, bis zu dem das Konto überzogen werden darf
	 */
	private Geldbetrag dispo;
	
	/**
	 * erzeugt ein Girokonto mit den angegebenen Werten
	 * @param inhaber Kontoinhaber
	 * @param kontonummer Kontonummer
	 * @param dispo Dispo
	 * @throws IllegalArgumentException wenn der inhaber null ist 
	 * 									oder der angegebene dispo negativ bzw. NaN ist 
	 * @throws UngueltigeKontonummerException wenn kontonummer ungültig ist
	 */
	public Girokonto(Kunde inhaber, long kontonummer, Geldbetrag dispo)
	{
		super(inhaber, kontonummer);
		if(dispo == null || dispo.isNegativ())
			throw new IllegalArgumentException("Der Dispo ist nicht gültig!");
		if(dispo.getWaehrung() != Waehrung.EURO)
			this.dispo = dispo.umrechnen(Waehrung.EURO);
		else
			this.dispo = dispo;
	}
	
	/**
	 * erzeugt ein leeres, nicht gesperrtes Standard-Girokonto
	 * von Max MUSTERMANN
	 */
	public Girokonto()
	{
		this(Kunde.MUSTERMANN, 99887766, new Geldbetrag(500));
	}
	
	/**
	 * liefert den Dispo
	 * @return Dispo von this
	 */
	public Geldbetrag getDispo() {
		return dispo;
	}

	/**
	 * setzt den Dispo neu
	 * @param dispo muss größer sein als 0
	 * @throws IllegalArgumentException wenn dispo negativ bzw. NaN ist
	 */
	public void setDispo(Geldbetrag dispo) {
		if(dispo == null || dispo.isNegativ())
			throw new IllegalArgumentException("Der Dispo ist nicht gültig!");
		this.dispo = dispo;
	}
	
	@Override
    public boolean ueberweisungAbsenden(
			Geldbetrag betrag,
    		String empfaenger,
			long nachKontonr,
    		long nachBlz,
			String verwendungszweck
	) throws GesperrtException {
		if (this.isGesperrt()) {
			System.out.println("Konto ist gesperrt");
			throw new GesperrtException(this.getKontonummer());
		}
	  	if (betrag == null || betrag.isNegativ()|| empfaenger == null || verwendungszweck == null) {
			System.out.println("Betrag ist null oder negativ, oder Empfänger ist null oder Verwendungszweck ist null");
			throw new IllegalArgumentException("Parameter fehlerhaft");
		}
	  	if (!getKontostand().plus(dispo).minus(betrag).isNegativ()) {
            setKontostand(getKontostand().minus(betrag));
			return true;
		}
      	else
        	return false;
    }
	
	@Override
	protected boolean pruefeWeiteres(Geldbetrag betrag) {
        return !getKontostand().plus(dispo).minus(betrag).isNegativ();
    }

	@Override
	protected void setKontoeigenschaften(Geldbetrag betrag) {}

	@Override
    public void ueberweisungEmpfangen(Geldbetrag betrag, String vonName, long vonKontonr, long vonBlz, String verwendungszweck)
    {
        if (betrag == null || betrag.isNegativ()|| vonName == null || verwendungszweck == null)
            throw new IllegalArgumentException("Parameter fehlerhaft");
        setKontostand(getKontostand().plus(betrag));
    }
    
    @Override
    public String toString()
    {
	    	String ausgabe = "-- GIROKONTO --" + System.lineSeparator() +
	    	super.toString() + System.lineSeparator()
	    	+ "Dispo: " + this.dispo;
	    	return ausgabe;
    }

	@Override
	public void waehrungswechsel(Waehrung waehrung) throws NullPointerException {
		if (waehrung == null) throw new NullPointerException();
		super.waehrungswechsel(waehrung);
		dispo = dispo.umrechnen(waehrung);
	}
}
