package bankprojekt.verwaltung;

import bankprojekt.basisdaten.*;
import bankprojekt.exceptions.GesperrtException;
import bankprojekt.fabriken.Girokontofabrik;
import bankprojekt.fabriken.Kontofabrik;
import bankprojekt.fabriken.Sparbuchfabrik;
import bankprojekt.nuetzliches.KontonummerNotFoundException;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import static java.util.stream.Collectors.*;

/**
 * verwaltet Konten
 */
public class Bank implements Serializable {
    /**
     * die Bankleitzahl
     */
    private final long bankleitzahl;

    /**
     * eine Liste von Konten mit einzigartiger Kontonummer
     */
    private final Map<Long, Konto> konten;

    /**
     * ein Zähler für Konten, um eine einzigartige Kontonummer zu erstellen
     */
    private long kontonummerNaechster;

    /**
     * ID des Dauerauftrags
     */
    private int dauerauftragId;

    /**
     * Map für Daueraufträge, mit ID des Auftrags als key und Kontonummer des Senders als value
     */
    private transient final Map<Integer, Future<?>> dauerauftraege;
    // darf laut Aufgabe weggelassen werden / transient sein
    /**
     * ein Konstruktor für eine Bank.
     * Die ersten Konten (Girokonto und Sparbuch) erhalten die Kontonummer 1
     * @param bankleitzahl eine einzigartige Nummer der Bank
     * @throws IllegalArgumentException wenn die Bankleitzahl kleiner gleich ß ist
     */
    public Bank(long bankleitzahl) {
        if (bankleitzahl <= 0) throw new IllegalArgumentException();
        this.bankleitzahl = bankleitzahl;
        this.konten = new HashMap<>();
        kontonummerNaechster = 1;
        dauerauftragId = 1;
        dauerauftraege = new HashMap<>();
    }

    /**
     * liefert die Bankleitzahl zurück
     * @return Bankleitzahl
     */
    public long getBankleitzahl() {
        return bankleitzahl;
    }

    /*
    FRAGE: Welche spätere Änderung/Erweiterung wird in diesem Programm durch den Einsatz des Musters leicht?
    Die Erweiterung ermöglicht ein vereinfachtes Ergänzen weiterer Kontotypen, ohne jedes Mal neu implementieren zu müssen, wie es in die Liste eingefügt wird.
     */
    /**
     * erstellt ein Konto nach der Kontofabrik
     * @param fabrik Fabrik für die Kontoerstellung
     * @param inhaber Kontoinhaber
     * @return einzigartige Kontonummer
     * @throws IllegalArgumentException wenn der Kunde null ist
     */
    public long kontoErstellen(Kontofabrik fabrik, Kunde inhaber) throws IllegalArgumentException
    {
        // Objekt erzeugen
        if(inhaber == null) throw new IllegalArgumentException("Kunde darf nicht null sein");
        Konto konto = fabrik.kontoErzeugen(inhaber, kontonummerNaechster);

        // Arbeit mit dem Objekt
        kontoEinfuegen(konto);
        return kontonummerNaechster++;
    }

    private void kontoEinfuegen(Konto konto) {
        konten.put(kontonummerNaechster,
                konto);
    }

    /**
     * liefert eine Auflistung von Kontonummer und Kontostand
     * zu jedem Konto in jeweils einer Zeile zurück
     * @return eine Liste von Kontonummern und Kontoständen
     */
    public String getAlleKonten() {
        StringBuilder liste = new StringBuilder();
        for(long kontonummer : konten.keySet()) {
            liste.append(
                    "[Kontonummer: " + konten.get(kontonummer).getKontonummerFormatiert() +
                    ", Kontostand: " + konten.get(kontonummer).getKontostand() + "]" +
                    System.lineSeparator()
            );
        }
        return liste.toString();
    }

    /**
     * liefert eine Liste aller gültigen Kontonummern in der Bank
     * @return eine Liste aller gültigen Kontonummern
     */
    public List<Long> getAlleKontonummern() {
        /*
        List<Long> liste = new ArrayList<Long>();
        for(long kontonummer : kontenliste.keySet()) {
            liste.add(kontonummer);
        }
        return liste;

         */

        // performanter
        return new ArrayList<>(konten.keySet());
    }

    /**
     * zahlt den angegebenen Betrag auf das Konto mit der Nummer "auf" ein
     * @param auf das Konto, auf das das Geld eingezahlt wird
     * @param betrag die Summe, die eingezahlt wird
     * @throws IllegalArgumentException wenn der Betrag kleiner gleich 0 ist
     * @throws IllegalArgumentException wenn die Kontonummer kleiner als 0 ist
     */
    public void geldEinzahlen(long auf, Geldbetrag betrag) throws IllegalArgumentException {
        if(betrag.compareTo(new Geldbetrag(0)) <= 0) throw new IllegalArgumentException();
        if(auf < 0) throw new IllegalArgumentException();
        for(Konto konto : konten.values()) {
            if (konto.getKontonummer() == auf) {
                konto.einzahlen(betrag);
                return;
            }
        }
        System.out.println("Das angegebene Konto wurde nicht gefunden.");
    }

    /**
     * löscht das Konto mit der angegebenen "nummer" und gibt
     * true zurück, wenn tatsächlich ein Konto gelöscht wurde,
     * false, wenn die Kontonummer gar nicht erst existierte
     * @param nummer Kontonummer des zu löschenden Kontos
     * @throws IllegalArgumentException wenn Kontonummer ist kleiner als 0
     * @return  true: wenn das Konto gelöscht wurde
     *          false: wenn das Konto nicht gefunden wurde
     */
    public boolean kontoLoeschen(long nummer) throws KontonummerNotFoundException{
        if(nummer < 0) throw new IllegalArgumentException();
        if(konten.containsKey(nummer)) {
            konten.remove(nummer);
            return true;
        }
        return false;
    }

    /**
     * liefert den Kontostand des Kontos mit der angegebenen "nummer" zurück.
     * @param nummer die Kontonummer, des Kontos
     * @throws IllegalArgumentException wenn die Kontonummer kleiner als 0 ist
     * @return der Kontostand
     */
    public Geldbetrag getKontostand(long nummer) throws IllegalArgumentException, KontonummerNotFoundException {
        if(nummer < 0) throw new IllegalArgumentException();
        for(Konto konto : konten.values()) {
            if (konto.getKontonummer() == nummer) {
                return konto.getKontostand();
            }
        }
        throw new KontonummerNotFoundException("Kontonummer " + nummer + " nicht gefunden");
    }

    /**
     * liefert das Konto der angegebenen Nummer zurück
     * @param nummer Kontonummer
     * @return Konto der Kontonummer
     */
    public Konto getKonto(long nummer) throws IllegalArgumentException, KontonummerNotFoundException {
        if (nummer < 0) throw new IllegalArgumentException("Die Kontonummer muss größer als 0 sein");
        Konto konto = konten.get(nummer);
        if (konto == null) throw new KontonummerNotFoundException("Konto wurde nicht in der Liste gefunden");
        return konto;
    }

    /**
     * überweist den genannten Betrag
     * vom überweisungsfähigem Konto mit der Nummer "vonKontonr"
     * zum überweisungsfähigen Konto mit der Nummer "nachKontonr"
     * und gibt zurück, ob die Überweisung geklappt hat.
     * Nur Bankinterne Überweisungen sind möglich
     *
     * @param vonKontonr das überweisende Konto
     * @param nachKontonr das empfangende Konto
     * @param betrag der Geldbetrag
     * @param verwendungszweck der Verwendungszweck
     *
     * @throws IllegalArgumentException wenn vonKontonr oder nachKontonr kleiner als 0 ist
     * @throws GesperrtException wenn das überweisende Konto gesperrt ist
     *
     * @return  true: Wenn die Überweisung erfolgreich war
     *          false: Wenn die Überweisung fehlgeschlagen ist, d.h.
     *                  wenn eines der Konten ein Sparbuch ist,
     *                  der Geldbetrag des Senders zu gering ist,
     *                  das Konto des Senders gesperrt ist.
     */
    public boolean geldUeberweisen(long vonKontonr, long nachKontonr, Geldbetrag betrag, String verwendungszweck) throws GesperrtException, IllegalArgumentException {
        if(vonKontonr < 0) throw new IllegalArgumentException();
        if(nachKontonr < 0) throw new IllegalArgumentException();

        UeberweisungsfaehigesKonto sender = null;
        UeberweisungsfaehigesKonto empfaenger = null;

        // Konten finden
        for(Konto konto : konten.values()) {
            // Sender finden
            if (konto.getKontonummer() == vonKontonr) {
                if (konto instanceof UeberweisungsfaehigesKonto) {
                    sender = (UeberweisungsfaehigesKonto) konto;
                }

                // Sender ist kein überweisungsfähiges Konto
                else {
                    System.out.println("Konto ist nicht überweisungsfähig.");
                    return false;
                }
            }

            // Empfänger finden
            if (konto.getKontonummer() == nachKontonr) {
                if (konto instanceof UeberweisungsfaehigesKonto) {
                    empfaenger = (UeberweisungsfaehigesKonto) konto;
                }

                // Empfänger ist ein Sparbuch (unter der Annahme, dass Sparbücher nicht an das eigene Konto überweisen können)
                else {
                    System.out.println("Empfänger ist kein überweisungsfähiges Konto");
                    return false;
                }
            }

            // beide wurden gefunden, Liste verlassen und überweisung starten
            if (sender != null && empfaenger != null) break;
        }

        if (sender == null || empfaenger == null) {
            System.out.println("Eines der Konten wurde nicht gefunden");
            return false;
        }

        boolean rueckmeldung = sender.ueberweisungAbsenden(betrag, empfaenger.getInhaber().getName(), nachKontonr, this.bankleitzahl, verwendungszweck);
        if(rueckmeldung) {
            empfaenger.ueberweisungEmpfangen(betrag, sender.getInhaber().getName(), vonKontonr, this.bankleitzahl, verwendungszweck);
        }
        else System.out.println("Überweisung konnte nicht abgesendet werden");
        return  rueckmeldung;
        /* Sender ist ein Sparbuch.
         * Empfänger ist ein Sparbuch.
         * Eines der Konten wurde nicht gefunden.
         * Der Sender hat ein gesperrtes Konto.
         * Konto ist nicht überweisungsfähig.
         * Kontostand zum Senden zu gering.
         */
    }

    /**
     * hebt den Betrag von einem Konto ab
     * @param auf die Kontonummer des Kontos
     * @param betrag der Betrag
     * @return  true, wenn die Abhebung geklappt hat
     *          false, wenn die Abhebung erfolglos war
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    public boolean geldAbheben(long auf, Geldbetrag betrag) throws IllegalArgumentException, GesperrtException {
        for (Konto konto : konten.values()) {
            if(konto.getKontonummer() == auf) {
                konto.abheben(betrag);
            }
        }
        return false;
    }

    /**
     * liefert eine Map zurück in der für jeden Kunden der Bank die Summe der Kontostände aller seiner Konten angegeben ist
     * @return eine Liste mit der Summe aller Kontostände eines Kunden
     */

    public Map<Kunde, Geldbetrag> getGesamtkontostaende() {
        Map<Kunde, Geldbetrag> ergebnis = new HashMap<>();
        for(Konto konto : konten.values()) {
            if (!(ergebnis.containsKey(konto.getInhaber()))) {
                ergebnis.put(konto.getInhaber(), konto.getKontostand());
            }
            else {
                Geldbetrag summieren = ergebnis.get(konto.getInhaber()).plus(konto.getKontostand()); // Zwischenspeichern aufgrund der folgenden Löschung
                ergebnis.remove(konto.getInhaber());
                ergebnis.put(konto.getInhaber(), summieren);
            }
        }
        return ergebnis;
    }

    /**
     * zahlt auf alle Konten von Kunden, die in diesem Jahr 18 werden, den betrag ein
     * @param geldbetrag der Betrag
     */
    public void schenkAnNeurwachsene(Geldbetrag geldbetrag) {
        int jetzigesJahr = LocalDate.now().getYear();
        konten  // zu Collection konvertieren (da Streams nur mit diesen arbeiten können)
                .values()
                // Stream öffnen
                .stream()
                // intermediate Operation
                .filter(konto->
                        jetzigesJahr - konto.getInhaber().getGeburtstag().getYear() == 18
                        )
                // terminal Operation
                .forEach( kontoWirdErwachsen ->
                        kontoWirdErwachsen.einzahlen(geldbetrag)
                );
    }

    /**
     * liefert eine Liste aller Kunden zurück, die ein Konto mit negativem Kontostand haben
     * (Kunden mit mehreren negativen Konten, werden einmal angezeigt)
     * @return die Liste
     */
    public List<Kunde> getKundenMitLeeremKonto() {
         return konten.values()
                .stream()
                .filter(konto ->
                        konto.getKontostand().isNegativ()
                        )
                .distinct()
                .map(konto ->
                        konto.getInhaber()
                    )
                .toList();

    }


    /**
     * liefert die Namen und Geburtstage aller Kunden der Bank, jeweils in einer Zeile.
     * Kunden werden bei mehreren Konten nicht doppelt angezeigt
     * Sortierung nach Monat und Tag des Geburtstags (nicht Jahr)
     * @return die Namen und Geburtstage der Kunden in einer Zeile
     */
    public String getKundengeburtstage() {
        return
        konten.values()
                .stream()
                // Sortierung
                .sorted((k1, k2) -> {
                   int monat1 = k1.getInhaber().getGeburtstag().getMonth().getValue();
                   int monat2 = k2.getInhaber().getGeburtstag().getMonth().getValue();

                    if (monat1 > monat2) return 1;
                    else if(monat1 < monat2) return -1;
                        else {
                            int tag1 = k1.getInhaber().getGeburtstag().getDayOfMonth();
                            int tag2 = k2.getInhaber().getGeburtstag().getDayOfMonth();
                            return Integer.compare(tag1, tag2);
                    }
                })
                // In String umwandeln
                .map(konto ->
                            "(" + konto.getInhaber().getName() + ", " + konto.getInhaber().getGeburtstag() + ")"
                        )
                // Einzigartige Elemente
                .distinct()
                // Elemente/Strings konkatenieren
                .collect(Collectors.joining(", "));
    }

    /**
     * liefert die Anzahl der Kunden zurück, die mindestens 67 sind
     * @return Anzahl der 67-jährigen Kunden
     */
    public long getAnzahlSenioren() {
        LocalDate jetzigesDatum = LocalDate.now();
        return konten.values()
                .stream()
                .filter(konto -> {
                    return konto.getInhaber().getGeburtstag().plusYears(67L).compareTo(jetzigesDatum) <= 0;
                })
                .distinct()
                .count();
    }

    /**
     * liefert eine Liste aller Kunden, deren Gesamteinlage auf all ihren Konten höchstens maximum beträgt
     * @param maximum maximaler Geldbetrag
     * @return die Liste
     */
    public List<Kunde> getAlleArmenKunden(Geldbetrag maximum) {
        return konten.values().stream()
                // Gruppierung durch Terminal Operation: Map mit Inhaber als Key und Liste der Geldbeträge als Value
                .collect(groupingBy(konto -> konto.getInhaber()))
                // Neue Map wird gestreamt
                .entrySet().stream()
                // Filtern nach dem Predicate mit einem entry als Parameter (d.h. Kunde, Liste aus Kontos)
                .filter(entry ->
                        // Die Liste im EntrySet mit den Kontos streamen
                        entry.getValue().stream()
                                // Kontos durch Kontostände ersetzen
                                .map(konto -> konto.getKontostand())
                                // Beträge zusammenfassen
                                .reduce(Geldbetrag.NULL_EURO, (geldbetrag1, geldbetrag2) -> geldbetrag1.plus(geldbetrag2))

                                .compareTo(maximum) <= 0
                )
                // Entry durch Kunden ersetzen
                .map(entry -> entry.getKey())
                .toList();
    }

    private static final ScheduledExecutorService dauerauftragService = Executors.newScheduledThreadPool(10);
    private static final ReentrantLock dauerauftraegeSperrung = new ReentrantLock();
    private static final ReentrantLock idSperrung = new ReentrantLock();

    /**
     * führt einen Dauerauftrag aus
     * @param vonKontonr Sender
     * @param nachKontonr Empfänger
     * @param geldbetrag Geldbetrag
     * @param verwendungszweck Verwendungszweck
     * @param anzahlTage Periode des Auftrags in Tagen
     * @return ID des Dauerauftrags
     * @throws IllegalArgumentException wenn anzahlTage ≤ 0 ist
     */
    public int dauerauftragEinrichten(long vonKontonr, long nachKontonr,
                                      Geldbetrag geldbetrag, String verwendungszweck,
                                      int anzahlTage) throws IllegalArgumentException {
        if (anzahlTage <= 0) throw new IllegalArgumentException("Anzahl der Tage muss mindestens 1 sein");

        idSperrung.lock();
        int id = dauerauftragId;
        idSperrung.unlock();

        Future<?> dauerauftragF = dauerauftragService.scheduleAtFixedRate(
                () -> {
                    try {
                        geldUeberweisen(vonKontonr, nachKontonr, geldbetrag, verwendungszweck);
                    } catch (GesperrtException e) {
                        throw new RuntimeException(e); // soll eigentlich weg, aber weiß noch nicht wie
                    }
                }, 0, anzahlTage, TimeUnit.DAYS
        );

        dauerauftraegeSperrung.lock();
        dauerauftraege.put(id, dauerauftragF);
        dauerauftraegeSperrung.unlock();

        return dauerauftragId++;
    }

    /**
     * beendet einen Dauerauftrag anhand der ID
     * @param id ID
     * @throws IllegalArgumentException wenn die ID ungültig ist
     */
    public void dauerauftragBeenden(int id) throws IllegalArgumentException{
        if(id <= 0) throw new IllegalArgumentException("Ungültige ID");
        dauerauftraegeSperrung.lock();
        dauerauftraege.remove(id).cancel(true);
        dauerauftraegeSperrung.unlock();
    }

    /**
     * speichert das komplette Bankobjekt in den angegebenen Zielstrom
     * mit allen seinen Informationen
     * @param ziel der Zielstrom
     * @throws IOException wenn ein Fehler auftritt
     */
    public void speichern (OutputStream ziel) throws IOException
    {
        try(ObjectOutputStream oos = new ObjectOutputStream(ziel)) {
            oos.writeObject(this);
        }
        catch(IOException e) {
            throw new IOException("Ein Fehler bei der Serialisierung ist aufgetreten");
        }
    }

    /**
     * liest aus der angegebenen Quelle ein Bankobjekt ein.
     * Geht dabei etwas schief,
     * soll eine leere Bank mit Bankleitzahl 0 zurückgegeben werden.
     * @param quelle Quelle des Streams
     * @return  übergeben Bank oder
     *          Bank mit der Bankleitszahl 0, wenn der Datenempfang fehlschlägt
     */
    public static Bank einlesen(InputStream quelle)
    {
        try(ObjectInputStream ois = new ObjectInputStream(quelle)) {
            Object empfangen = ois.readObject();
            if (empfangen instanceof Bank) return (Bank) empfangen;
            else return new Bank(0);
        } catch (IOException | ClassNotFoundException e) {
            return new Bank(0);
        }
    }

    public static void main(String args[]) throws IOException
    {
        // Zwei Banken mit Konten anlegen

        Bank bank1 = new Bank(123);

        Kunde anna = new Kunde("Anna", "Adenaur", "Ampelstraße 1", LocalDate.parse("2000-01-01"));
        Kunde bernd = new Kunde("Bernd", "Bauer", "Bärenstraße 2", LocalDate.parse("1980-10-03"));
        Kunde christine = new Kunde("Christine", "Chalk", "Christenstraße 3", LocalDate.parse("2003-10-30"));

        bank1.kontoErstellen(new Girokontofabrik(), anna);
        bank1.kontoErstellen(new Sparbuchfabrik(), anna);
        bank1.kontoErstellen(new Girokontofabrik(), bernd);
        bank1.kontoErstellen(new Sparbuchfabrik(), bernd);
        bank1.kontoErstellen(new Girokontofabrik(), christine);
        bank1.kontoErstellen(new Sparbuchfabrik(), christine);

        Bank bank2 = new Bank(456);

        Kunde dora = new Kunde ("Dora", "Dachshund", "Danziger Straße 4", LocalDate.parse("1960-04-20"));

        bank2.kontoErstellen(new Girokontofabrik(), anna);
        bank2.kontoErstellen(new Sparbuchfabrik(), anna);
        bank2.kontoErstellen(new Girokontofabrik(), dora);
        bank2.kontoErstellen(new Sparbuchfabrik(), dora);

        // ZIP-Datei mit entry erstellen und Objekte speichern
        try (FileOutputStream fos = new FileOutputStream("bankdatei.zip");
             ZipOutputStream zos = new ZipOutputStream(fos))
        {
            zos.putNextEntry(new ZipEntry("ersteBank.dat"));
            // Im baos Zwischenspeichern, da sonst beim close des oos alle anderen Streams geschlossen werden
            ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
            bank1.speichern(baos1);
            zos.write(baos1.toByteArray());
            zos.closeEntry();

            zos.putNextEntry(new ZipEntry("zweiteBank.dat"));
            ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
            bank2.speichern(baos2);
            zos.write(baos2.toByteArray());
            zos.closeEntry();
            zos.finish();
        }

        try (FileInputStream fis = new FileInputStream("bankdatei.zip");
             ZipInputStream zis = new ZipInputStream(fis))
        {
            // iteriert über eine beliebige Anzahl von ZIP-Einträgen / Entry
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null)
            {
            // Wie in Betriebssysteme und Netzwerke
                // ByteArray, da ObjectInputStream ein größeren Bündel zum Lesen braucht, d.h. Buffer
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int geleseneBytes;

                // liest und packt sie in den buffer, Anzahl der gelesenen Bytes wird zurückgegeben, das letzte füllt den Buffer nicht komplett aus
                // -1 wenn der Stream leer ist
                while ((geleseneBytes = zis.read(buffer)) != -1)
                {
                    // schreibt den buffer mit geleseneBytes-Länge, d.h. variabler Länge max. 4096
                    baos.write(buffer, 0, geleseneBytes);
                }

                // zurück zu einem InputStream zum lesen
                ByteArrayInputStream bais =
                        new ByteArrayInputStream(baos.toByteArray());

                Bank bank = einlesen(bais);
                System.out.println(bank.getAlleKonten());

                zis.closeEntry();
            }
        }
    }

}
