# Bankprojekt

Uni-Projekt aus dem 3. Semester (Angewandte Informatik, HTW Berlin). Ausgangspunkt war vorgegebener Code für Konten, Kunden und eine Bank. Diesen habe ich über das Semester schrittweise um fortgeschrittene Java- und Programmierkonzepte erweitert.

## Inhalt

| Bereich | Was umgesetzt wurde | Wo |
|---|---|---|
| **Vererbung & Abstraktion** | Kontohierarchie mit `Konto`, `UeberweisungsfaehigesKonto`, `Girokonto`, `Sparbuch`, `Festgeldkonto`, `Kinderkonto`; Währungsumrechnung über das Enum `Waehrung` | `bankprojekt.basisdaten` |
| **Entwurfsmuster** | Fabrik (`Kontofabrik`), Beobachter (`DepotBeobachter`), MVC für die Oberfläche | `bankprojekt.fabriken`, `bankprojekt.aktienhandel`, `bankprojekt.oberflaeche` |
| **Generics** | Eigene sortierte, verkettete Liste mit Filterbedingung (`SortierteListe<T extends Comparable<? super T>>`, `Probe<X>`) | `generisch` |
| **Lambdas & Streams** | Auswertungen in der Bank (z. B. Kunden mit leerem Konto, Geburtstage, Anzahl der Senioren), eigene Vergleicher, Nullstellensuche mit `DoubleUnaryOperator` | `bankprojekt.verwaltung.Bank`, `sortiererei`, `mathematik` |
| **Multithreading** | Aktienhandel mit asynchronen Kauf-/Verkaufsaufträgen (`Future`), Kursänderungen per `ScheduledExecutorService`, Synchronisation mit `ReentrantLock` und `Condition`; Daueraufträge in der Bank | `bankprojekt.aktienhandel`, `Bank` |
| **Oberfläche** | JavaFX-Kontoansicht, einmal im Code und einmal mit FXML, Datenbindung über Properties | `bankprojekt.oberflaeche`, `src/main/resources` |
| **Ein-/Ausgabe** | Speichern und Einlesen der Bank per Serialisierung, formatierte Ausgabe mit `printf` und `Locale` | `Bank.speichern()`, `Bank.einlesen()`, `Formatierer` |
| **Testen** | Unit-Tests mit JUnit 5, Mocking mit Mockito (gemockte Konten, Kalender und Beobachter), Prüfung von Grenz- und Fehlerfällen | `src/test/java` |

## Voraussetzungen

- Java 21
- Maven

## Starten

```bash
# Oberfläche starten (JavaFX)
mvn javafx:run

# Tests ausführen
mvn test
```

Nach `mvn test` liegt ein Testabdeckungsbericht (JaCoCo) unter `target/site/jacoco/index.html`. Beim Kompilieren läuft zusätzlich SpotBugs zur statischen Codeanalyse.

## Projektstruktur

```
src/main/java
├── bankprojekt
│   ├── aktienhandel     Aktien, Aktienkonto, Depot-Beobachter
│   ├── basisdaten       Konten, Kunde, Geldbetrag, Währung
│   ├── exceptions       eigene Exceptions
│   ├── fabriken         Kontofabriken
│   ├── oberflaeche      JavaFX-Oberflächen
│   └── verwaltung       Bank
├── generisch            generische sortierte Liste
├── mathematik           Nullstellensuche
├── sortiererei          Vergleicher und Sortierung
└── spielereien          kleine Übungs- und Ausprobierklassen
src/test/java            Unit-Tests
```
