package bankprojekt;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Girokonto;
import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Kunde;
import bankprojekt.oberflaeche.KontoOberflaeche;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * Kontroller für Konto und KontoOberflaeche
 */
public class KontoController {

    /**
     * Das Konto mit den aktuellen Daten des Kontos
     */
    private Konto model;

    /**
     * Die Anzeigeoberfläche des Kontos
     */
    KontoOberflaeche view;

    /**
     * Die Stage
     */
    private Stage stage;

    /**
     * erstellt einen neuen Controller
     * @param stage das Hauptfenster
     *
     */
    public KontoController(Stage stage) {
        if (stage == null)
            throw new NullPointerException("Stage darf nicht null sein");
        this.stage = stage;

        model = new Girokonto(new Kunde(
                "Bob", "Baumeister",
                "Brandenburger Straße 2", LocalDate.now()),
                10143, new Geldbetrag(2000));
    }

    /**
     * Liefert das Konto-Modell zurück
     * @return Konto-Modell
     */
    public Konto getModel() {
        return model;
    }

    /**
     * Liefert die Oberfläche zurück
     * @return Oberfläche
     */
    public KontoOberflaeche getView() {
        return view;
    }

    /**
     * Schließt das Fenster
     */
    public void schliessen() {
        stage.close();
    }
}
