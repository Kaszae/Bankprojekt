package generisch;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.sql.Time;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Girokonto;
import bankprojekt.basisdaten.Kunde;

/**
 * eine sehr primitive Liste
 * @author Doro
 * @param <T> Datentyp der Elemente in der Liste
 */
public class SortierteListe<T extends Comparable<? super T>> {
	/**
	 * ein Element der Liste
	 * @author Doro
	 *
	 */
	private class Element
	{
		private T wert;
		private Element naechster;
		/**
		 * erstellt ein Element der Liste mit Inhalt w und 
		 * Nachfolger n
		 * @param w Inhalt des neuen Elementes
		 * @param n sein Nachfolger
		 */
		public Element(T w, Element n)
		{ 
			wert = w;
			naechster = n;
		}
	}

	/**
	 * "Zeiger" auf das erste Element der Liste
	 */
	private Element anfang = null;
	
	/**
	 * Die von allen Elementen zu erfüllende Bedingung
	 */
	private Probe<? super T> bedingung;

	/**
	 * erstellt eine leere Liste, deren Elemente die bedingung erfüllen müssen
	 * @param bedingung zu überprüfende bedingung für alle Elemente in der Liste
	 * @throws IllegalArgumentException wenn bedingung null ist
	 */
	public SortierteListe(Probe<? super T> bedingung)
	{
		if(bedingung == null)
			throw new IllegalArgumentException();
		this.bedingung = bedingung;
	}
	
	/**
	 * fügt den angegebenen Wert in die Liste ein, wenn es die Bedingung erfüllt
	 * @param w einzufügender Wert
	 */
	public void add(T w)
	{
		if(bedingung.isOk(w))
		{

			Element neu = new Element(w, null);
			Element zeiger = anfang;
			if(zeiger == null)
			{
           			anfang = neu;
        		}
        		else if(zeiger.wert.compareTo(w) > 0)
        		{
                		neu.naechster = anfang;
                		anfang = neu;
        		}
        		else
       			{
            			while(zeiger.naechster != null 
            					&& zeiger.naechster.wert.compareTo(w) < 0)
            			{
                			zeiger = zeiger.naechster;
            			}
            			neu.naechster = zeiger.naechster;
            			zeiger.naechster = neu;
        		}
		}
	}

	
	@Override
	public String toString()
	{
		String ausgabe = "[";
		Element zeiger = anfang;
		while(zeiger != null)
		{
			ausgabe += zeiger.wert + ", ";
			zeiger = zeiger.naechster;
		}
		ausgabe += "]";
		return ausgabe;
	}
	
	/**
	 * liefert das erste Element dieser Liste zurück und entfernt es gleichzeitig
	 * @return das erste Element aus dieser Liste
	 * @throws LeerException wenn this keine Elemente enthält.
	 */
	public T getSpitze()
	{
		if(anfang == null)
			throw new LeerException();
		T erstes = anfang.wert;
		anfang = anfang.naechster;
		return erstes;
			
	}


	/**
	 * fügt alle neuen Elemente aus neueMitglieder zu this hinzu, sofern sie die Probe erfüllen.
	 * @param neueMitglieder neue Mitglieder
	 * @throws NullPointerException wenn neueMitglieder null ist
	 */
	public void addAll(Collection<? extends T> neueMitglieder) {
		LaesstAllesZu probe = new LaesstAllesZu();
		for(T element : neueMitglieder) {
			if(probe.isOk(element)) {
				this.add(element);
			}
		}
	}

	/**
	 * entfernt alle Elemente der Liste unter der gegebenen Bedingung
	 * @param bedingung die Bedingung
	 * @throws LeerException wenn this leer ist
	 * @throws NullPointerException wenn bedingung null ist
	 */
	public  void remove(Probe<? super T> bedingung) throws LeerException {
		testListeLeer();

		Element kopf = new Element(null, anfang); // Hilfselement vor dem Anfang
		Element vorheriges = kopf;
		Element momentanes = anfang;

		while(momentanes != null) {
			if(bedingung.isOk(momentanes.wert)) {
				vorheriges.naechster = momentanes.naechster; // entferne ein Element
			}
			else {
				vorheriges = momentanes; // iteriere weiter ohne Entfernung
			}
			momentanes = momentanes.naechster;
		}
		anfang = kopf.naechster; // falls das erste Element entfernt wurde
	}

	/**
	 * prüft, ob die Liste leer ist und wirft in dem Fall eine Exception
	 * @throws LeerException wenn this leer ist
	 */
	private void testListeLeer() throws LeerException{
		if (anfang == null) {
			throw new LeerException();
		}
	}

	/**
	 * entfernt alle Elemente aus this, die größer sind als element
	 * @param element das Vergleichselement
	 * @throws LeerException wenn die Liste leer ist
	 * @throws NullPointerException wenn l null ist
	 */
	// lieber remove aufrufen
	public <E extends Comparable<? super T>> void removeAllBigger(E element) throws LeerException{

		// this ist leer
		testListeLeer();

		// anfang prüfen
		if (anfang != null && element.compareTo(anfang.wert) > 0) {
			anfang = null;
			return;
		}

		Element zeiger = anfang;

		// Rest prüfen
		while(zeiger.naechster != null) {
			if(element.compareTo(zeiger.naechster.wert) > 0) {
				zeiger.naechster = null;
					break;
				}
			zeiger = zeiger.naechster;


		}

	}

	/**
	 * EigeneListe ausprobieren
	 * @param args wird nicht verwendet
	 */
	public static void main(String args[])
	{
		SortierteListe<Integer> l = 
				new SortierteListe<Integer>(new LaesstAllesZu());
				//EigeneListe(Probe<Integer> bedingung)
		l.add(1);
		l.add(2);
		System.out.println(l);
		l.add(5);
		System.out.println(l);

		SortierteListe<String> woerter = 
				new SortierteListe<>(new FaengtAnMitAProbe());
		woerter.add("Adalbert");
		woerter.add("Bertha");
		woerter.add("Anna");
		woerter.add("Anton");
		woerter.add("Zacharias");
		System.out.println(woerter);



		/*
		SortierteListe<Exception> dasGingAllesSchief =
				new SortierteListe<>(new FehlerNiedrigsterEbene());
		dasGingAllesSchief.add(new IllegalArgumentException());
		dasGingAllesSchief.add(new ArithmeticException());
		System.out.println(dasGingAllesSchief);
		*/

		Kunde ich = new Kunde("Dorothea", "Hubrich", "zuhause", "13.07.76");
		Girokonto g1 = new Girokonto(ich, 1234, new Geldbetrag(0));
		Girokonto g2 = new Girokonto(ich, 999, new Geldbetrag(1000));
		Girokonto g3 = new Girokonto(ich, 34567, new Geldbetrag(70));
		
		SortierteListe<Girokonto> kontoliste = 
				new SortierteListe<>(new LaesstAllesZu());
		kontoliste.add(g1);
		kontoliste.add(g2);
		kontoliste.add(g3);
		System.out.println(kontoliste);

		// main-Methode Aufgabe 1
		SortierteListe<Date> daten = new SortierteListe<>(new LaesstAllesZu());
		Collection<Time> times = new ArrayList<>();
		Time t1 = new Time(10_000L);
		Time t2 = new Time(20_000L);
		Time t3 = new Time(30_000L);
		Time t4 = new Time(40_000L);
		Time t5 = new Time(50_000L);

		times.add(t1);
		times.add(t2);
		times.add(t3);
		times.add(t4);
		times.add(t5);

		daten.addAll(times);
		System.out.println("Hinzugefügte Uhrzeiten: " + daten);

		/*// //////////////////////*/
		// main-Methode Aufgabe 2

		Timestamp loeschelement = new Timestamp(35_000L);
		daten.removeAllBigger(loeschelement);
		System.out.println("Lösche alles, was größer als " + loeschelement + "ist: " + daten);

		/*// //////////////////////*/
		// main-Methode Aufgabe 3

		times.add(t2);
		times.add(t3);
		times.add(t2);
		times.add(t3);

		LaesstAllesZu bedingung = new LaesstAllesZu();
		daten.remove(bedingung);
		System.out.println("Alle Elemente löschen: " + daten);
	}
}
