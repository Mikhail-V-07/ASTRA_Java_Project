package astra.ui.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TopBar extends HBox {

    private final Label pageTitle;
    private final Label lastUpdatedLabel;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    public TopBar(Runnable refreshAction) {

        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(18, 30, 18, 30));
        setSpacing(20);
        getStyleClass().add("top-bar");

        pageTitle = new Label("Mission Overview");
        pageTitle.getStyleClass().add("top-bar-title");

        lastUpdatedLabel = new Label("Last updated: --:--:--");
        lastUpdatedLabel.getStyleClass().add("last-updated");

        Button refreshButton = new Button("Refresh");
        refreshButton.getStyleClass().add("refresh-button");
        refreshButton.setOnAction(event -> refreshAction.run());

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        getChildren().addAll(
                pageTitle,
                spacer,
                lastUpdatedLabel,
                refreshButton
        );

        updateTime();
    }

    public void setPageTitle(String title) {
        pageTitle.setText(title);
    }

    public void updateTime() {
        lastUpdatedLabel.setText(
                "Last updated: " +
                        LocalDateTime.now().format(TIME_FORMAT)
        );
    }
}
