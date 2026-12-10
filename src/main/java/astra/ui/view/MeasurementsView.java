package astra.ui.view;

import astra.model.CrewMember;
import astra.model.Measurement;
import astra.model.enums.DataOrigin;
import astra.model.enums.MeasurementType;
import astra.monitoring.MeasurementService;
import astra.monitoring.MeasurementValidationException;
import astra.monitoring.MonitoringService;
import astra.repository.AlertRepository;
import astra.repository.CrewMemberRepository;
import astra.repository.MeasurementRepository;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MeasurementsView extends VBox {

    private final CrewMemberRepository crewRepository =
            new CrewMemberRepository();

    private final MeasurementRepository measurementRepository =
            new MeasurementRepository();

    private final MeasurementService measurementService =
            new MeasurementService(
                    measurementRepository,
                    new MonitoringService(new AlertRepository())
            );

    private final TableView<Measurement> table =
            new TableView<>();

    private final ComboBox<CrewMember> crewBox =
            new ComboBox<>();

    private final ComboBox<MeasurementType> typeBox =
            new ComboBox<>();

    private final TextField valueField = new TextField();

    private final Label countLabel =
            new Label("0 measurements");

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd MMM, HH:mm:ss");

    private Map<Integer, String> crewNames = new HashMap<>();

    public MeasurementsView() {

        setSpacing(22);
        setPadding(new Insets(25, 30, 25, 30));
        getStyleClass().add("dashboard");

        // Heading
        Label title = new Label("Measurements");
        title.getStyleClass().add("dashboard-title");

        Label subtitle = new Label(
                "Monitor and record astronaut health indicators"
        );
        subtitle.getStyleClass().add("dashboard-subtitle");

        VBox heading = new VBox(5, title, subtitle);

        // Manual measurement form
        Label formTitle = new Label("Record Manual Measurement");
        formTitle.getStyleClass().add("section-title");

        crewBox.setPromptText("Select crew member");
        crewBox.setPrefWidth(220);

        crewBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(CrewMember member) {
                return member == null ? "" : member.getName();
            }

            @Override
            public CrewMember fromString(String string) {
                return null;
            }
        });

        typeBox.getItems().setAll(MeasurementType.values());
        typeBox.setPromptText("Select indicator");
        typeBox.setPrefWidth(220);

        valueField.setPromptText("Measurement value");

        Button recordButton = new Button("Record Measurement");
        recordButton.getStyleClass().add("primary-button");
        recordButton.setOnAction(event -> recordMeasurement());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(event -> refreshData());

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);

        form.add(crewBox, 0, 0);
        form.add(typeBox, 1, 0);
        form.add(valueField, 2, 0);
        form.add(recordButton, 3, 0);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);

        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);

        ColumnConstraints c3 = new ColumnConstraints();
        c3.setHgrow(Priority.ALWAYS);

        form.getColumnConstraints().addAll(c1, c2, c3);

        VBox formPanel = new VBox(15, formTitle, form);
        formPanel.getStyleClass().add("dashboard-panel");

        // Measurements table
        Label tableTitle = new Label("Recorded Measurements");
        tableTitle.getStyleClass().add("section-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox tableHeader = new HBox(
                12,
                tableTitle,
                spacer,
                countLabel,
                refreshButton
        );

        tableHeader.setAlignment(Pos.CENTER_LEFT);

        createTableColumns();

        VBox tablePanel = new VBox(
                15,
                tableHeader,
                table
        );

        tablePanel.getStyleClass().add("dashboard-panel");

        VBox.setVgrow(tablePanel, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(
                heading,
                formPanel,
                tablePanel
        );

        refreshData();
    }

    private void createTableColumns() {

        TableColumn<Measurement, String> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getId())
                )
        );

        TableColumn<Measurement, String> crewColumn =
                new TableColumn<>("Crew Member");

        crewColumn.setCellValueFactory(data -> {
            int crewId = data.getValue().getCrewMemberId();

            return new ReadOnlyStringWrapper(
                    crewNames.getOrDefault(
                            crewId,
                            "Crew #" + crewId
                    )
            );
        });

        TableColumn<Measurement, String> typeColumn =
                new TableColumn<>("Indicator");

        typeColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getType().name()
                                .replace('_', ' ')
                )
        );

        TableColumn<Measurement, String> valueColumn =
                new TableColumn<>("Value");

        valueColumn.setCellValueFactory(data -> {
            Measurement measurement = data.getValue();

            return new ReadOnlyStringWrapper(
                    String.format(
                            "%.2f %s",
                            measurement.getValue(),
                            measurement.getType().getUnit()
                    )
            );
        });

        TableColumn<Measurement, String> timeColumn =
                new TableColumn<>("Time");

        timeColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getTimestamp()
                                .format(formatter)
                )
        );

        TableColumn<Measurement, String> sourceColumn =
                new TableColumn<>("Source");

        sourceColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getOrigin().name()
                )
        );

        table.getColumns().addAll(
                idColumn,
                crewColumn,
                typeColumn,
                valueColumn,
                timeColumn,
                sourceColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.setPlaceholder(
                new Label("No measurements recorded")
        );
    }

    private void recordMeasurement() {

        try {

            CrewMember crewMember = crewBox.getValue();
            MeasurementType type = typeBox.getValue();

            if (crewMember == null || type == null) {
                showMessage(
                        "Missing Information",
                        "Select a crew member and measurement type."
                );
                return;
            }

            double value = Double.parseDouble(
                    valueField.getText().trim()
            );

            Measurement measurement = new Measurement(
                    crewMember.getId(),
                    type,
                    value,
                    LocalDateTime.now(),
                    DataOrigin.MANUAL
            );

            measurementService.record(measurement);

            valueField.clear();

            refreshData();

            showMessage(
                    "Success",
                    "Measurement successfully recorded."
            );

        } catch (NumberFormatException e) {

            showMessage(
                    "Invalid Input",
                    "Enter a valid numeric measurement value."
            );

        } catch (MeasurementValidationException e) {

            showMessage(
                    "Invalid Measurement",
                    e.getMessage()
            );

        } catch (IllegalArgumentException e) {

            showMessage(
                    "Invalid Measurement",
                    e.getMessage()
            );

        } catch (SQLException e) {

            showMessage(
                    "Database Error",
                    "Unable to save measurement."
            );

            e.printStackTrace();
        }
    }

    public void refreshData() {

        try {

            List<CrewMember> crewMembers =
                    crewRepository.findAll();

            List<Measurement> measurements =
                    measurementRepository.findAll();

            crewNames.clear();

            for (CrewMember member : crewMembers) {
                crewNames.put(
                        member.getId(),
                        member.getName()
                );
            }

            crewBox.getItems().setAll(crewMembers);

            table.getItems().setAll(measurements);

            countLabel.setText(
                    measurements.size() + " measurements"
            );

        } catch (SQLException e) {

            countLabel.setText("Database error");

            e.printStackTrace();

            showMessage(
                    "Database Error",
                    "Unable to load measurements."
            );
        }
    }

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
