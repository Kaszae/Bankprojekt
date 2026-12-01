package bankprojekt.oberflaeche;

import bankprojekt.KontoController;
import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Waehrung;
import bankprojekt.exceptions.GesperrtException;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.io.IOException;

/**
 * Kontooberfläche die FXML verwendet
 */
public class KontoOberflaecheFXML {
    private Pane flaeche;
    private Text txtUeberschrift;
    private GridPane gridAnzeige;

    /**
     * Anzeige der Kontonummer
     */
    @FXML private Text nummer;
    /**
     * Anzeige des Kontostandes
     */
    @FXML private Text stand;

    /**
     * Anzeige und Änderung des Gesperrt-Zustandes
     */
    @FXML private CheckBox gesperrt;
    /**
     * Anzeige und Änderung der Adresse des Kontoinhabers
     */
    @FXML private TextArea adresse;



    /**
     * Auswahl des Betrags für eine Kontoaktion
     */
    @FXML private TextField betrag;
    /**
     * Auswahl für die Währung des Betrages für eine Kontoaktion
     */
    @FXML private ChoiceBox<Waehrung> waehrung;
    /**
     * löst eine Einzahlung aus
     */
    @FXML private Button einzahlen;
    /**
     * löst eine Abhebung aus
     */
    @FXML private Button abheben;

    @FXML private Text meldung;



    /**
     * MVC-Kontroller für die Oberfläche
     */
    private KontoController mvcController;

    /**
     * Modell des Kontos
     */
    private Konto model;

    /**
     * Erzeugt eine neue Oberfläche mithilfe der Datei
     * KontoFXML.fxml
     * @param mvcController der Controller dieser View
     * @throws IOException wenn die Oberflächen-FXML-Datei nicht gelesen werden kann
     */
    public KontoOberflaecheFXML(KontoController mvcController) throws IOException {
        this.mvcController = mvcController;
        this.model = mvcController.getModel();

        FXMLLoader loader =
                new FXMLLoader(
                getClass().getResource("/KontoFXML.fxml")
        );

        loader.setController(this);


        flaeche = loader.load();
    }

    public Parent getView() {
        return flaeche;
    }


    @FXML
    private void initialize() {

        nummer.setText(model.getKontonummerFormatiert());

        waehrung.setItems(FXCollections.observableArrayList(Waehrung.values()));

        gesperrt.selectedProperty().bindBidirectional(
                model.gesperrtProperty());

        stand.textProperty().bind(
                model.kontostandProperty().asString());
        stand.fillProperty().bind(
                Bindings.when(model.positivProperty())
                        .then(Color.GREEN)
                        .otherwise(Color.RED)
        );

        gesperrt.selectedProperty().bindBidirectional(model.gesperrtProperty());

        adresse.textProperty().bindBidirectional(
                model.getInhaber().adresseProperty()
        );
        adresse.focusedProperty().addListener((obs, alt, neu) -> {
            meldung.setText("Adresse geändert: " + model.getInhaber().getAdresse());
        });
    }

    /**
     * Liefert das Model, das durch die Oberfläche gestartet wird.
     * @return das Model
     */
    @FXML public Konto getModel() {
        return this.model;
    }

    /**
     * Zahl betrag in das Konto ein.
     */
    @FXML
    private void einzahlen() {
        try {
            model.einzahlen(new Geldbetrag(
                    Double.parseDouble(betrag.getText()),
                    waehrung.getValue()));
            meldung.setText("Einzahlung erfolgreich.");
        } catch (NumberFormatException e) {
            meldung.setText("Ungültige Nummer.");
        }catch (IllegalArgumentException e) {
            meldung.setText("Betrag darf nicht negativ oder null sein. Währung darf nicht null sein.");
        }
    }

    /**
     * Hebt betrag vom Konto ab.
     * @throws GesperrtException wenn das Konto gesperrt ist
     */
    @FXML
    private void abheben() throws GesperrtException {
        try {
            boolean erfolg = model.abheben(new Geldbetrag(Double.parseDouble(betrag.getText()), waehrung.getValue()));
            if (erfolg) {
                meldung.setText("Abhebung erfolgreich.");
            } else {
                meldung.setText("Abhebung nicht möglich.");
            }
        } catch (NumberFormatException e) {
            meldung.setText("Ungültige Nummer.");
        } catch (GesperrtException e) {
            meldung.setText("Konto ist gesperrt.");
        } catch (IllegalArgumentException e) {
            meldung.setText("Betrag darf nicht negativ oder null sein. Währung darf nicht null sein.");
        }
    }
}
