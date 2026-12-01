package bankprojekt.aktienhandel;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Konto;
import bankprojekt.exceptions.GesperrtException;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * stellt ein Konto für Aktien dar
 * @author michael
 */
public class Aktienkonto extends Konto {
    /**
     * Aktiendepot mit key: Wertpapierkennnummer der Aktie
     *              und value: Anzahl
     */
    private final Map<String, Integer> aktiendepot = new ConcurrentHashMap<>();

    private static final ExecutorService kaufService = Executors.newCachedThreadPool();
    private static final ExecutorService verkaufService = Executors.newCachedThreadPool();

    private List<DepotBeobachter> depotBeobachter = new LinkedList<>();

    @Override
    protected boolean pruefeWeiteres(Geldbetrag betrag) {
        return betrag.compareTo(getKontostand()) <= 0;
    }

    @Override
    protected void setKontoeigenschaften(Geldbetrag betrag) {}

    /**
     * wartet asynchron, bis der Preis der Aktie mit der gewünschten
     * Wertpapierkennnummer unter den angegebenen Höchstpreis gefallen ist.
     * Anschließend wird anzahl Stück gekauft und speichert sie in aktiendepot ab.
     * Wenn der Kontostand zu dem Zeitpunkt nicht ausreicht oder
     * die Wertpapierkennnummer nicht existiert, wird nichts gekauft.
     * @param wkn Wertpapierkennnummer
     * @param anzahl Anzahl der kaufenden Aktien
     * @param hoechstpreis höchster Preis bei dem die Aktie gekauft werden darf
     * @return der bezahlte Gesamtkaufpreis
     * @throws IllegalArgumentException wenn anzahl < 1 ist,
     *                                  wenn der hoechstpreis negativ ist,
     *                                  wenn die wkn nicht existiert / Aktie nicht gefunden wurde,
     *
     *
     */
    public Future<Geldbetrag> kaufauftrag(
            String wkn, int anzahl, Geldbetrag hoechstpreis) throws IllegalArgumentException {
        if(wkn == null) throw new NullPointerException();
        if(anzahl < 1) throw new IllegalArgumentException();
        if(hoechstpreis == null) throw new NullPointerException();
        if(hoechstpreis.isNegativ()) throw new IllegalArgumentException();

        Aktie aktie = Aktie.getAktie(wkn);
        if (aktie == null) return CompletableFuture.completedFuture(new Geldbetrag(0));;

        return kaufService.submit(() -> {
            Geldbetrag aktuellerGesamtkaufpreis;

            aktie.getKursSperrung().lock();
            try {
                // Bedingung
                while(aktie.getKurs().compareTo(hoechstpreis) > 0) {
                    aktie.getKursBedingung().await();
                }
                aktuellerGesamtkaufpreis = aktie.getKurs().mal(anzahl);

            } finally { // finally da innerhalb des try-Blocks eine Exception geworfen wird
                aktie.getKursSperrung().unlock();
            }

            getKontostandSperrung().lock();
            if (getKontostand().compareTo(aktuellerGesamtkaufpreis) < 0)
                return new Geldbetrag(0);
            setKontostand(getKontostand().minus(aktuellerGesamtkaufpreis));
            getKontostandSperrung().unlock();

            // zum Depot neu hinzufügen oder Anzahl aktualisieren
            if(aktiendepot.get(wkn) == null) {
                aktiendepot.put(wkn, anzahl);
            }
            else
                aktiendepot.replace(wkn, anzahl + aktiendepot.get(wkn));

            // Depot-Beobachter benachrichtigen
            this.benachrichtigen();

            return aktuellerGesamtkaufpreis;
        });
    }

    /**
     * wartet asynchron, bis der Kurs der Aktie minimalspreis erreicht hat
     * und verkauft den kompletten Depotbestand dieser Aktie.
     * Gibt den Gesamterlös zurück.
     * Kein Verkauf, wenn es keine Aktie zu wkn gibt und gibt 0 zurück.
     *
     * @param wkn Wertpapierkennnummer
     * @param minimalpreis Minimalspreis
     * @return Gesamterlös oder Geldbetrag in Höhe von 0, wenn die Aktie nicht im Depot ist
     * @throws IllegalArgumentException wenn minimalpreis negativ ist,
     *                                  wenn die Aktie auf dem Markt nicht gefunden wird
     */
    public Future<Geldbetrag> verkaufauftrag(String wkn, Geldbetrag minimalpreis) throws IllegalArgumentException {

        // Parameter prüfen
        if(wkn == null) throw new NullPointerException();
        if(minimalpreis == null) throw new NullPointerException();
        if(minimalpreis.isNegativ()) throw new IllegalArgumentException();

        // Aktie holen
        Aktie aktie = Aktie.getAktie(wkn);
        if (aktie == null) throw new IllegalArgumentException("Die Aktie existiert nicht.");

        if(aktiendepot.get(wkn) == null) {
            return CompletableFuture.completedFuture(new Geldbetrag(0));
        }


        return verkaufService.submit(() -> {
            Geldbetrag gesamterloes;

            aktie.getKursSperrung().lock();
            try {
                while (aktie.getKurs().compareTo(minimalpreis) < 0)
                    aktie.getKursBedingung().await();
                gesamterloes = aktie.getKurs().mal(aktiendepot.get(wkn));

            } finally {
                aktie.getKursSperrung().unlock();
            }

            getKontostandSperrung().lock();
            try {
                setKontostand(getKontostand().plus(gesamterloes));

            } finally {
                getKontostandSperrung().unlock();
            }

            aktiendepot.remove(wkn);

            // Depot-Beobachter benachrichtigen
            this.benachrichtigen();

            return gesamterloes;
        });
    }

    public static void main(String[] args) throws ExecutionException, InterruptedException {
        Aktie adidas = new Aktie("A1EWWW", new Geldbetrag(164.75));
        Aktie deutscheBank = new Aktie("514000", new Geldbetrag(32.81));
        Aktie sap = new Aktie("716460", new Geldbetrag(210.50));


        Aktienkonto konto = new Aktienkonto();
        konto.einzahlen(new Geldbetrag(500_000));

        Aktienkonto konto2 = new Aktienkonto();
        konto2.einzahlen(new Geldbetrag(300_000));



        // gleiches Konto, gleiche Aktie. Anzahl sollte zusammengefasst werden
        Future<Geldbetrag> adidas1 = konto.kaufauftrag("A1EWWW", 10, new Geldbetrag(155));
        System.out.println(adidas1.get());

        Future<Geldbetrag> adidas2 = konto.kaufauftrag("A1EWWW", 5, new Geldbetrag(152));
        System.out.println(adidas2.get());

        Future<Geldbetrag> adidasVerkaufen = konto.verkaufauftrag("A1EWWW", new Geldbetrag(130));
        System.out.println("Adidas verkauft: " + adidasVerkaufen.get());



        // verschiedene Konten, gleiche Aktie
        Future<Geldbetrag> deutscheBank1 = konto.kaufauftrag("514000", 13, new Geldbetrag(31));
        System.out.println("deutscheBank verkauft: " + deutscheBank1);
        Future<Geldbetrag> deutscheBank2 = konto2.kaufauftrag("514000", 13, new Geldbetrag(31));

        // sonstiges
        Future<Geldbetrag> sap1 = konto.kaufauftrag("716460", 3, new Geldbetrag(600)); // lange wartender Thread
        Future<Geldbetrag> sap2 = konto.kaufauftrag("716460", 3, new Geldbetrag(1000)); // sofortige Ausführung

        Future<Geldbetrag> sap3 = konto2.kaufauftrag("716460", 3, new Geldbetrag(1000)); // sofortige Ausführung
        Future<Geldbetrag> sap4 = konto2.kaufauftrag("716460", 3, new Geldbetrag(1000)); // sofortige Ausführung
        Future<Geldbetrag> sap5 = konto2.kaufauftrag("716460", 3, new Geldbetrag(1000)); // sofortige Ausführung

        kaufService.shutdown();
        verkaufService.shutdown();
    }

    /**
     * ruft die aktualisieren() für alle Beobachter auf
     */
    protected void benachrichtigen() {
        depotBeobachter.stream().forEach(beobachter -> beobachter.aktualisieren());
    }

    /**
     * fügt beobachter der Beobachterliste hinzu
     * @param beobachter Beobachter
     * @throws NullPointerException wenn der Beobachter null ist
     */
    public void anmelden(DepotBeobachter beobachter) {
        if (beobachter == null) throw new NullPointerException("Beobachter darf nicht null sein.");
        depotBeobachter.add(beobachter);
    }

    /**
     * entfernt beobachter aus der Beobachterliste
     * @param beobachter Beobachter
     * @throws NullPointerException wenn der Beobachter null ist
     */
    public void abmelden(DepotBeobachter beobachter) {
        if (beobachter == null) throw new NullPointerException("Beobachter darf nicht null sein.");
        depotBeobachter.remove(beobachter);
    }
}
