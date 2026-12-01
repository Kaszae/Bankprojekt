package bankprojekt.aktienhandel;

import bankprojekt.basisdaten.Geldbetrag;

import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Eine Aktie, die ständig ihren Kurs verändert
 * @author Doro
 *
 */
public class Aktie {
	
	private static Map<String, Aktie> alleAktien = new ConcurrentHashMap<>();
	private String wkn;
	private Geldbetrag kurs;
	private int zeit;

	private static ScheduledExecutorService kursAendernService = Executors.newScheduledThreadPool(20);

	// Lock mit Condition für kurs
	private final ReentrantLock KURS_SPERRUNG = new ReentrantLock();
	private final Condition KURS_BEDINGUNG = KURS_SPERRUNG.newCondition();

	/**
	 * gibt die Aktie mit der gewünschten Wertpapierkennnummer zurück
	 * @param wkn Wertpapierkennnummer
	 * @return Aktie mit der angegebenen Wertpapierkennnummer oder null, wenn es diese WKN
	 * 		nicht gibt.
	 * @throws IllegalArgumentException wenn die Aktie nicht gefunden wird
	 */
	public static Aktie getAktie(String wkn) throws IllegalArgumentException {
		Aktie ergebnis = alleAktien.values().stream()
				.filter(aktie -> aktie.getWkn().equals(wkn))
				.findFirst()
				.orElse(null);
		return ergebnis;
	}
	
	/**
	 * erstellt eine neue Aktie mit den angegebenen Werten
	 * @param wkn Wertpapierkennnummer
	 * @param k aktueller Kurs
	 * @throws IllegalArgumentException wenn einer der Parameter null bzw. negativ ist
	 * 		                            oder es eine Aktie mit dieser WKN bereits gibt
	 */
	public Aktie(String wkn, Geldbetrag k) {
		if(wkn == null || k == null) throw new NullPointerException();
		if (k.isNegativ()) throw new IllegalArgumentException("Geldbetrag muss positiv sein");

		this.wkn = wkn;
		this.kurs = k;
		this.zeit = new Random().nextInt(5) + 1;

		if (alleAktien.containsKey(wkn)) throw new IllegalArgumentException("Aktie bereits vorhanden");
		alleAktien.put(wkn, this);

		kursAendernService.scheduleAtFixedRate(() -> kursAenderung(), 0, zeit, TimeUnit.SECONDS);
	}

	/**
	 * Wertpapierkennnummer
	 * @return WKN der Aktie
	 */
	public String getWkn() {
		return wkn;
	}

	/**
	 * aktueller Kurs
	 * @return Kurs der Aktie
	 */
	public Geldbetrag getKurs() {
		return kurs;
	}

	/**
	 * Lese-Sperrung für die Kursänderung
	 * @return Lese-Sperrung der WKN
	 */
	public Lock getKursSperrung() {
		return KURS_SPERRUNG;
	}

	/**
	 * kursCondition
	 * @return aktuellerKurs
	 */
	public Condition getKursBedingung() {
		return KURS_BEDINGUNG;
	}

	/**
	 * nimmt eine Veränderung des Kurses vor von bis zu 3 Prozent vor
	 * Schreibsperrung integriert
	 */
	private void kursAenderung() {
		double prozent = new Random().nextDouble(-3, 3) / 100;

		KURS_SPERRUNG.lock();
		try {
			if (prozent > 0)
				kurs = kurs.plus(kurs.mal(prozent));
			else if(prozent < 0)
				kurs = kurs.minus(kurs.mal(Math.abs(prozent)));
			KURS_BEDINGUNG.signalAll(); // bescheid geben, da beim Kauf und Verkauf auf eine Kursänderung gewartet wird
		} finally {
			KURS_SPERRUNG.unlock();
		}
	}
}
