package bankprojekt;

import bankprojekt.oberflaeche.KontoOberflaeche;
import bankprojekt.oberflaeche.KontoOberflaecheFXML;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Startet die Kontoanzeige
 */
public class KontoStarter extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        KontoController controller = new KontoController(stage);
        KontoOberflaecheFXML view = new KontoOberflaecheFXML(controller);


        Scene scene = new Scene(view.getView(), 400, 400);
        stage.setScene(scene);
        stage.setTitle("Kontoübersicht");
        stage.show();

    }
}
