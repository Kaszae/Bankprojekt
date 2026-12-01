package spielereien;

import java.time.LocalDate;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.exceptions.GesperrtException;
import bankprojekt.basisdaten.Kunde;
import bankprojekt.fabriken.Girokontofabrik;
import bankprojekt.fabriken.Kontofabrik;
import bankprojekt.nuetzliches.KontonummerNotFoundException;
import bankprojekt.verwaltung.Bank;

/**
 * probiert die Stream-Methoden der Bank-Klasse aus
 */
public class Bankspielereien {
	/**
	 * Methoden zur Stream-Aufgabe ausprobieren
	 * @param args wird nicht verwendet
	 */
	public static void main(String[] args) throws GesperrtException, KontonummerNotFoundException {
		Bank bank = new Bank(12345);
		int aktuellesJahr = LocalDate.now().getYear();
		Kunde opa = new Kunde("Opa", "Otto", "Altersheim", LocalDate.of(aktuellesJahr - 70, 3, 1));
		Kunde oma = new Kunde("Oma", "Emma", "Altersheim", LocalDate.of(aktuellesJahr - 67, 12, 5));
		Kunde kind = new Kunde("Kind", "Klein", "zuhause", LocalDate.of(aktuellesJahr - 8, 2, 28));
		Kunde teenager = new Kunde("Teenager", "Mittel", "zuhause", LocalDate.of(aktuellesJahr - 15, 6, 18));
		Kunde geradeErwachsen = new Kunde("Erwachsen", "Neu", "zuhause", LocalDate.of(aktuellesJahr - 18, 1, 1));
		Kunde nochNichtGanzErwachsen = new Kunde("Erwachsen", "Fast", "zuhause", LocalDate.of(aktuellesJahr - 18, 12, 31));
		Kunde mama = new Kunde("Mama", "Erna", "zuhause", LocalDate.of(aktuellesJahr - 42, 3, 5));
		Kunde papa = new Kunde("Papa", "Hugo", "zuhause", LocalDate.of(aktuellesJahr - 43, 7, 15));
		Kunde senior = new Kunde("Uropa", "Heinz", "Neben dem Friedhof", LocalDate.of(aktuellesJahr - 95, 2, 28));
		Kontofabrik girokontofabrik = new Girokontofabrik();

		bank.kontoErstellen(girokontofabrik, opa);
		bank.kontoErstellen(girokontofabrik, opa);
		bank.kontoErstellen(girokontofabrik, opa);
		bank.kontoErstellen(girokontofabrik, oma);
		bank.kontoErstellen(girokontofabrik, kind);
		bank.kontoErstellen(girokontofabrik, kind);
		bank.kontoErstellen(girokontofabrik, teenager);
		bank.kontoErstellen(girokontofabrik, geradeErwachsen);
		bank.kontoErstellen(girokontofabrik, geradeErwachsen);
		bank.kontoErstellen(girokontofabrik, nochNichtGanzErwachsen);
		bank.kontoErstellen(girokontofabrik, mama);
		bank.kontoErstellen(girokontofabrik, mama);
		bank.kontoErstellen(girokontofabrik, mama);
		bank.kontoErstellen(girokontofabrik, mama);
		bank.kontoErstellen(girokontofabrik, papa);
		bank.kontoErstellen(girokontofabrik, senior);


		System.out.println(bank.getKontostand(8));
		System.out.println(bank.getKontostand(8));
		System.out.println(bank.getKundenMitLeeremKonto());

		bank.geldAbheben(4, new Geldbetrag(500));

		System.out.println(bank.getKundengeburtstage());

		System.out.println(bank.getAnzahlSenioren());

		System.out.println(bank.getAlleArmenKunden(new Geldbetrag(100)));
		
	}
}
