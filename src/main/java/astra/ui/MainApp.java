package astra.ui;

import astra.ui.controller.MainController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        MainController controller = new MainController();

        Scene scene = new Scene(
                controller.getView(),
                1440,
                900
        );

        URL css = getClass().getResource(
                "/astra/ui/style/astra.css"
        );

        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("ASTRA | Astronaut Status Tracking & Risk Assessment");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
        stage.setOnCloseRequest(event -> controller.shutdown());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
