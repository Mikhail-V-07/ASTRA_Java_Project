package astra.ui.component;

import astra.model.CrewMember;
import astra.model.enums.ScenarioType;
import astra.simulation.SimulationEngine;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Panel on the Mission Overview screen that lets the user
 * choose simulation scenarios, change the update interval
 * and pause or resume the simulation.
 */
public class SimulationControls extends VBox {

    private static final String ALL_CREW = "All crew members";

    private final SimulationEngine engine;

    // Crew members in the same order as in targetBox (after "All crew members")
    private final List<CrewMember> crew = new ArrayList<>();

    private final ComboBox<String> targetBox = new ComboBox<>();
    private final ComboBox<String> scenarioBox = new ComboBox<>();
    private final ComboBox<String> intervalBox = new ComboBox<>();
    private final Button pauseButton = new Button("Pause");
    private final Label statusLabel = new Label();
    private final Label scenariosLabel = new Label();

    public SimulationControls(SimulationEngine engine) {

        this.engine = engine;

        setSpacing(10);
        getStyleClass().add("dashboard-panel");

        Label title = new Label("Simulation Control");
        title.getStyleClass().add("section-title");

        // Who the scenario is applied to
        targetBox.getItems().add(ALL_CREW);
        targetBox.getSelectionModel().selectFirst();
        targetBox.setPrefWidth(200);

        // Scenario names shown to the user
        for (ScenarioType scenario : ScenarioType.values()) {
            scenarioBox.getItems().add(formatScenario(scenario));
        }
        scenarioBox.getSelectionModel().selectFirst();
        scenarioBox.setPrefWidth(180);

        Button applyButton = new Button("Apply Scenario");
        applyButton.getStyleClass().add("refresh-button");
        applyButton.setOnAction(event -> applyScenario());

        // Update interval in seconds
        intervalBox.getItems().addAll("5 s", "10 s", "15 s", "30 s");
        intervalBox.setValue(engine.getIntervalSeconds() + " s");
        intervalBox.setOnAction(event -> changeInterval());

        pauseButton.setOnAction(event -> togglePause());

        HBox controlsRow = new HBox(
                10,
                createCaption("APPLY TO"),
                targetBox,
                createCaption("SCENARIO"),
                scenarioBox,
                applyButton,
                createCaption("INTERVAL"),
                intervalBox,
                pauseButton
        );
        controlsRow.setAlignment(Pos.CENTER_LEFT);

        statusLabel.getStyleClass().add("status-text");
        scenariosLabel.getStyleClass().add("card-description");
        scenariosLabel.setWrapText(true);

        getChildren().addAll(title, controlsRow, statusLabel, scenariosLabel);

        updateStatus();
    }

    // Called by MainController whenever the crew list is loaded
    public void setCrew(List<CrewMember> crewMembers) {

        String selected = targetBox.getValue();

        crew.clear();
        crew.addAll(crewMembers);

        targetBox.getItems().clear();
        targetBox.getItems().add(ALL_CREW);

        for (CrewMember member : crew) {
            targetBox.getItems().add(member.getName());
        }

        // Keep the previous choice if it still exists
        if (selected != null && targetBox.getItems().contains(selected)) {
            targetBox.setValue(selected);
        } else {
            targetBox.getSelectionModel().selectFirst();
        }

        updateStatus();
    }

    private void applyScenario() {

        if (!engine.isStarted()) {
            statusLabel.setText("Simulation is not running. Add crew members first.");
            return;
        }

        int scenarioIndex = scenarioBox.getSelectionModel().getSelectedIndex();
        int targetIndex = targetBox.getSelectionModel().getSelectedIndex();

        if (scenarioIndex < 0 || targetIndex < 0) {
            statusLabel.setText("Select a crew member and a scenario first.");
            return;
        }

        ScenarioType scenario = ScenarioType.values()[scenarioIndex];

        if (targetIndex == 0) {
            engine.setScenario(scenario);
        } else {
            // Index 0 is "All crew members", so crew index is one less
            CrewMember member = crew.get(targetIndex - 1);
            engine.setScenario(member.getId(), scenario);
        }

        updateStatus();
    }

    private void changeInterval() {

        String text = intervalBox.getValue();

        if (text == null) {
            return;
        }

        // "15 s" -> 15
        long seconds = Long.parseLong(text.replace(" s", ""));
        engine.setIntervalSeconds(seconds);

        updateStatus();
    }

    private void togglePause() {

        if (!engine.isStarted()) {
            statusLabel.setText("Simulation is not running. Add crew members first.");
            return;
        }

        if (engine.isPaused()) {
            engine.resume();
        } else {
            engine.pause();
        }

        updateStatus();
    }

    // Shows whether the simulation runs and which scenario each astronaut has
    private void updateStatus() {

        if (!engine.isStarted()) {
            statusLabel.setText("Simulation stopped");
            scenariosLabel.setText("No crew members are being simulated.");
            pauseButton.setText("Pause");
            return;
        }

        if (engine.isPaused()) {
            statusLabel.setText("Simulation paused");
            pauseButton.setText("Resume");
        } else {
            statusLabel.setText("Simulation running | new measurements every "
                    + engine.getIntervalSeconds() + " seconds");
            pauseButton.setText("Pause");
        }

        StringBuilder text = new StringBuilder("Current scenarios: ");

        for (int i = 0; i < crew.size(); i++) {
            CrewMember member = crew.get(i);
            ScenarioType scenario = engine.getScenario(member.getId());

            if (i > 0) {
                text.append(",  ");
            }

            text.append(member.getName()).append(" - ");

            if (scenario == null) {
                text.append("not simulated");
            } else {
                text.append(formatScenario(scenario));
            }
        }

        scenariosLabel.setText(text.toString());
    }

    private Label createCaption(String text) {
        Label caption = new Label(text);
        caption.getStyleClass().add("card-caption");
        return caption;
    }

    // GRADUAL_DEVIATION -> "Gradual deviation"
    private String formatScenario(ScenarioType scenario) {
        String name = scenario.name().replace('_', ' ').toLowerCase();
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }
}
