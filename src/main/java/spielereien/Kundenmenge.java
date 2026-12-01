package spielereien;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;

import bankprojekt.basisdaten.Kunde;

/**
 * verwaltet eine Menge von Kunden
 * @author Doro
 */
public class Kundenmenge {
	/**
	 * erstellt eine Menge von Kunden und löscht die unnötigen
	 * wieder
	 * @param args
	 */
	public static void main(String[] args) {
		Kunde anna = new Kunde("Anna", "Müller", "hier", LocalDate.parse("1979-05-14"));
		Kunde berta = new Kunde("Berta", "Beerenbaum", "hier", LocalDate.parse("1980-03-15"));
		Kunde chris = new Kunde("Chris", "Tall", "hier", LocalDate.parse("1979-01-07"));
		Kunde anton = new Kunde("Anton", "Meier", "hier", LocalDate.parse("1982-10-23"));
		Kunde bert = new Kunde("Bert", "Chokowski", "hier", LocalDate.parse("1970-12-24"));
		Kunde doro = new Kunde("Doro", "Hubrich", "hier", LocalDate.parse("1976-07-13"));

		Set<Kunde> menge = new TreeSet<Kunde>();
		menge.add(anna);
		menge.add(berta);
		menge.add(chris);
		menge.add(anton);
		menge.add(bert);
		menge.add(doro);

		int zaehler = 0;

		System.out.println("////////////////////////////////////////////////////////////////////////////////" +System.lineSeparator() + "Kunden in der Menge: ");
		for(Kunde kunde : menge) {
			System.out.println(kunde.getName());
			zaehler++;
		}

		System.out.println("////////////////////////////////////////////////////////////////////////////////" +System.lineSeparator()+ "Anzahl der Kunden: " + zaehler);


		Scanner tastatur = new Scanner(System.in);
		System.out.println("////////////////////////////////////////////////////////////////////////////////");
		System.out.println("Nach welchem Namen wollen Sie suchen? ");
		String gesucht = tastatur.nextLine();

		for(Kunde kunde : menge) {
			if (gesucht.compareTo(kunde.getNachname()) == 0) {
				System.out.println(kunde);
				return;
			}
		}

		System.out.println("////////////////////////////////////////////////////////////////////////////////");
		System.out.println("Kunden mit Anfangsbuchstaben A im Vornamen werden gelöscht...");
		/*menge.removeIf(new Predicate<Kunde>() {
			Predicate<Kunde> vornamePruefer = new Predicate<Kunde>() {
				@Override
				public boolean test(Kunde kunde) {
					return kunde.getVorname().charAt(0) == 'A';
				}
			};
		});

		 */


		System.out.println("////////////////////////////////////////////////////////////////////////////////"+System.lineSeparator() + "Kunden in der Menge: ");
		for(Kunde kunde : menge) {
			System.out.println(kunde.getName());
		}

		TreeSet<Kunde> neueMenge = new TreeSet<Kunde>(Comparator.comparing(Kunde::getGeburtstag));
		neueMenge.addAll(menge);
		System.out.println("////////////////////////////////////////////////////////////////////////////////"+System.lineSeparator() + "Kunden in der Menge: ");
		for(Kunde kunde : neueMenge) {
			System.out.println(kunde.getGeburtstag() + ", " + kunde.getName());
		}
	}
}
