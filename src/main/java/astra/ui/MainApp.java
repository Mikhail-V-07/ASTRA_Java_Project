package astra.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        Label label = new Label("AEGIS System Initialized");

        StackPane root = new StackPane(label);

        Scene scene = new Scene(root, 900, 600);

        stage.setTitle("AEGIS - Medical Monitoring System");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
