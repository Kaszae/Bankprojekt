package spielereien;

/**
 * benutzt die Enum Ampel
 */
public class AmpelSpielereien {
	/**
	 * default-Konstruktor
	 */
	public AmpelSpielereien(){}
	/**
	 * probiert die Möglichkeiten einer Enum aus
	 * @param args wird nicht verwendet
	 */
	public static void main(String[] args) {
		Ampel a = Ampel.ROT;
		System.out.println(a.toString());
		a = Ampel.GRUEN;
		System.out.println(a + " " + a.ordinal() + " " + a.getFarbe());
		
		String eingabe = "ROT";
		a = Ampel.valueOf(eingabe);
		System.out.println(a.name() + " " + a.ordinal() + " " + a.getFarbe());
		System.out.println("Nach " + a + " kommt " + a.getNaechstePhase());
		
		if(a == Ampel.ROT_GELB)
			System.out.println("Bitte bereitmachen...");
		
		switch(a) {
		case ROT -> System.out.println("Stopp - gilt auch für Rad-, E-Scooterfahrer und Fußgänger");
		case ROT_GELB -> System.out.println("Bereitmachen");
		case GRUEN -> System.out.println("Mit Umsicht fahren");
		case GELB -> System.out.println("Wenn noch möglich, bremsen");
		case null -> System.out.println("Fehler!!!");
		}
		
		Ampel[] alleFarben = Ampel.values();
		for(Ampel ampel: alleFarben) {
			System.out.println(ampel);
		}
	}

}







/*

*/
