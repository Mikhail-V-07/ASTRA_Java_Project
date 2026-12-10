package astra.ui.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class Sidebar extends VBox {

    private final Button dashboardButton;
    private final Button crewButton;
    private final Button measurementsButton;
    private final Button alertsButton;
    private final Button casesButton;
    private final Button protocolsButton;

    public Sidebar(
            Runnable dashboardAction,
            Runnable crewAction,
            Runnable measurementsAction,
            Runnable alertsAction,
            Runnable casesAction,
            Runnable protocolsAction) {

        setPrefWidth(230);
        setMinWidth(230);
        setPadding(new Insets(25, 15, 20, 15));
        setSpacing(12);
        setAlignment(Pos.TOP_LEFT);
        getStyleClass().add("sidebar");

        Label logo = new Label("ASTRA");
        logo.getStyleClass().add("sidebar-logo");

        Label subtitle = new Label("MISSION CONTROL");
        subtitle.getStyleClass().add("sidebar-subtitle");

        VBox logoSection = new VBox(5, logo, subtitle);
        logoSection.setPadding(new Insets(5, 10, 30, 10));

        Label navigationLabel = new Label("NAVIGATION");
        navigationLabel.getStyleClass().add("sidebar-section");

        dashboardButton = createButton("Mission Overview");
        crewButton = createButton("Crew Members");
        measurementsButton = createButton("Measurements");
        alertsButton = createButton("Alerts");
        casesButton = createButton("Medical Cases");
        protocolsButton = createButton("Medical Protocols");

        dashboardButton.setOnAction(event -> dashboardAction.run());
        crewButton.setOnAction(event -> crewAction.run());
        measurementsButton.setOnAction(event -> measurementsAction.run());
        alertsButton.setOnAction(event -> alertsAction.run());
        casesButton.setOnAction(event -> casesAction.run());
        protocolsButton.setOnAction(event -> protocolsAction.run());

        getChildren().addAll(
                logoSection,
                navigationLabel,
                dashboardButton,
                crewButton,
                measurementsButton,
                alertsButton,
                casesButton,
                protocolsButton
        );

        setActiveButton(dashboardButton);
    }

    private Button createButton(String text) {
        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.getStyleClass().add("nav-button");

        return button;
    }

    public void setActiveButton(Button activeButton) {

        Button[] buttons = {
                dashboardButton,
                crewButton,
                measurementsButton,
                alertsButton,
                casesButton,
                protocolsButton
        };

        for (Button button : buttons) {
            button.getStyleClass().remove("nav-button-active");
        }

        activeButton.getStyleClass().add("nav-button-active");
    }

    public Button getDashboardButton() {
        return dashboardButton;
    }

    public Button getCrewButton() {
        return crewButton;
    }

    public Button getMeasurementsButton() {
        return measurementsButton;
    }

    public Button getAlertsButton() {
        return alertsButton;
    }

    public Button getCasesButton() {
        return casesButton;
    }

    public Button getProtocolsButton() {
        return protocolsButton;
    }
}
