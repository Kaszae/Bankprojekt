package bankprojekt.oberflaeche;

import bankprojekt.KontoController;
import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Konto;
import bankprojekt.exceptions.GesperrtException;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.collections.FXCollections;
import javafx.event.EventType;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.Parent;
import bankprojekt.basisdaten.Waehrung;

import java.awt.event.TextEvent;

/**
 * Eine Oberfläche für ein einzelnes Konto. Man kann einzahlen
 * und abheben und sperren und die Adresse des Kontoinhabers 
 * ändern
 * @author Doro
 *
 */
public class KontoOberflaeche{
	private BorderPane flaeche;
	private Text txtUeberschrift;
	private GridPane gridAnzeige;
	private Text txtNummer;
	private Text txtStand;
	private HBox boxAktionen;
	private Text txtGesperrt;
	private Text txtAdresse;
	
	/**
	 * Anzeige und Änderung des Gesperrt-Zustandes
	 */
	private CheckBox gesperrt;
	/**
	 * Anzeige der Kontonummer
	 */
	private Text nummer;
	/**
	 * Anzeige des Kontostandes
	 */
	private Text stand;
	/**
	 * Anzeige und Änderung der Adresse des Kontoinhabers
	 */
	private TextArea adresse;
	/**
	 * Auswahl des Betrags für eine Kontoaktion
	 */
	private TextField betrag;
	/**
	 * Auswahl für die Währung des Betrages für eine Kontoaktion
	 */
	private ChoiceBox<Waehrung> waehrung;
	/**
	 * löst eine Einzahlung aus
	 */
	private Button einzahlen;
	/**
	 * löst eine Abhebung aus
	 */
	private Button abheben;
	/**
	 * Anzeige von Meldungen über Kontoaktionen
	 */
	private Text meldung;

	/**
	 * Anzeige, ob das Konto gesperrt ist
	 */
	private Text gesperrtAnzeige;

	/**
	 * Kontroller des Kontos
	 */
	private KontoController controller;

	/**
	 * Modell des Kontos
	 */
	Konto model;
	
	/**
	 * erstellt die Oberfläche
	 */
	public KontoOberflaeche(KontoController controller)
	{
		if (controller == null) throw new NullPointerException("Kontroller darf nicht null sein");
		this.controller = controller;
		this.model = controller.getModel();

		flaeche = new BorderPane();
		txtUeberschrift = new Text("Ein Konto verändern");
		txtUeberschrift.setFont(new Font("Sans Serif", 25));
		BorderPane.setAlignment(txtUeberschrift, Pos.CENTER);
		flaeche.setTop(txtUeberschrift);

		gridAnzeige = new GridPane();
		gridAnzeige.setPadding(new Insets(20));
		gridAnzeige.setVgap(10);
		gridAnzeige.setAlignment(Pos.CENTER);

			txtNummer = new Text("Kontonummer: " + model.getKontonummerFormatiert()); // ist statisch, d.h. ändert sich nicht
		txtNummer.setFont(new Font("Sans Serif", 15));
		gridAnzeige.add(txtNummer, 0, 0);
		nummer = new Text();
		nummer.setFont(new Font("Sans Serif", 15));
		GridPane.setHalignment(nummer, HPos.RIGHT);
		gridAnzeige.add(nummer, 1, 0);

		txtStand = new Text("Kontostand:");
		txtStand.setFont(new Font("Sans Serif", 15));
		gridAnzeige.add(txtStand, 0, 1);
		stand = new Text();
		stand.setFont(new Font("Sans Serif", 15));
		GridPane.setHalignment(stand, HPos.RIGHT);
		gridAnzeige.add(stand, 1, 1);

		txtGesperrt = new Text("Gesperrt: ");
		txtGesperrt.setFont(new Font("Sans Serif", 15));
		gridAnzeige.add(txtGesperrt, 0, 2);
		gesperrt = new CheckBox();
		GridPane.setHalignment(gesperrt, HPos.RIGHT);
		gridAnzeige.add(gesperrt, 1, 2);

		txtAdresse = new Text("Adresse: ");
		txtAdresse.setFont(new Font("Sans Serif", 15));
		gridAnzeige.add(txtAdresse, 0, 3);
		adresse = new TextArea();
		adresse.setPrefColumnCount(25);
		adresse.setPrefRowCount(2);
		GridPane.setHalignment(adresse, HPos.RIGHT);
		gridAnzeige.add(adresse, 1, 3);

		meldung = new Text("Willkommen lieber Benutzer");
		meldung.setFont(new Font("Sans Serif", 15));
		meldung.setFill(Color.RED);
		gridAnzeige.add(meldung,  0, 4, 2, 1);

		gesperrtAnzeige = new Text();
		gesperrtAnzeige.setFont(new Font("Sans Serif", 15));
		gridAnzeige.add(gesperrtAnzeige,  1, 2, 4, 1);

		flaeche.setCenter(gridAnzeige);

		boxAktionen = new HBox();
		boxAktionen.setSpacing(10);
		boxAktionen.setAlignment(Pos.CENTER);

		betrag = new TextField("100.00");
		waehrung = new ChoiceBox<Waehrung>();
		waehrung.setItems(FXCollections.observableArrayList(Waehrung.values()));
		waehrung.getSelectionModel().select(0);
		boxAktionen.getChildren().add(betrag);
		boxAktionen.getChildren().add(waehrung);
		einzahlen = new Button("Einzahlen");
		boxAktionen.getChildren().add(einzahlen);
		abheben = new Button("Abheben");
		boxAktionen.getChildren().add(abheben);

		flaeche.setBottom(boxAktionen);

		/// /////////////////

		// Kontostand automatisch aktualisieren
		txtStand.textProperty().bind(
				Bindings.concat("Kontostand: ", model.kontostandProperty().asString())
		);

		// Farbe Kontostand automatische aktualisieren
		txtStand.fillProperty().bind(
				Bindings.when(model.positivProperty())
						.then(Color.GREEN)
						.otherwise(Color.RED)
		);

		// einzahlen

		einzahlen.setOnAction(e -> controller.getModel().einzahlen(
				new Geldbetrag(
						Double.parseDouble(betrag.getText()),
						waehrung.getValue())));



		// abheben

		abheben.setOnAction(e -> {
            try {
                controller.getModel().abheben(
                        new Geldbetrag(
								Double.parseDouble(betrag.getText()),
                                waehrung.getValue()));
            } catch (GesperrtException ex) {
                throw new RuntimeException(ex);
            }
        });




		// Gesperrt anzeigen
		gesperrt.selectedProperty().bindBidirectional(model.gesperrtProperty());

		gesperrtAnzeige.textProperty().bind(
				Bindings.when(model.gesperrtProperty())
						.then("Konto ist gesperrt")
						.otherwise("Konto aktiv")
		);


		// Adresse ändern
		adresse.textProperty().bindBidirectional(
				model.getInhaber().adresseProperty()
		);

		adresse.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
			if (!isFocused) {
				Alert alert = new Alert(Alert.AlertType.INFORMATION);
				alert.setContentText(
						"Adresse wurde aktualisiert: " + adresse.getText()
				);
				alert.show();
			}
		});
	}

	/**
	 * gibt die Oberfläche zum Einfügen in den Scene-Graphen zurück
	 * @return die gefüllte Oberfläche
	 */
	public Parent getView() {
		return flaeche;
	}
}
