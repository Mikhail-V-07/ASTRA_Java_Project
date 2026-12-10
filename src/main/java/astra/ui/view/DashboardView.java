package astra.ui.view;

import astra.model.Alert;
import astra.model.CrewMember;
import astra.model.Measurement;
import astra.model.enums.AlertStatus;
import astra.repository.AlertRepository;
import astra.repository.CrewMemberRepository;
import astra.repository.MeasurementRepository;
import astra.repository.MedicalCaseRepository;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DashboardView extends VBox {

    private final CrewMemberRepository crewRepository =
            new CrewMemberRepository();

    private final AlertRepository alertRepository =
            new AlertRepository();

    private final MeasurementRepository measurementRepository =
            new MeasurementRepository();

    private final MedicalCaseRepository caseRepository =
            new MedicalCaseRepository();

    // Dashboard summary values
    private final Label crewValue = new Label("--");
    private final Label alertsValue = new Label("--");
    private final Label casesValue = new Label("--");
    private final Label measurementsValue = new Label("--");

    // Measurements table
    private final TableView<Measurement> measurementsTable =
            new TableView<>();



    private final TableColumn<Measurement, String> crewColumn =
            new TableColumn<>("Crew Member");

    private Map<Integer, String> crewNames = Map.of();

    // Active alerts section
    private final VBox alertsList = new VBox(12);

    private final Label monitoringStatus =
            new Label("Connecting to database...");

    private final DateTimeFormatter timeFormatter =
            DateTimeFormatter.ofPattern("dd MMM, HH:mm:ss");


    public DashboardView() {

        setSpacing(22);
        setPadding(new Insets(25, 30, 25, 30));
        getStyleClass().add("dashboard");

        // Heading
        Label title = new Label("Mission Overview");
        title.getStyleClass().add("dashboard-title");

        Label subtitle = new Label(
                "Real-time crew health and mission monitoring"
        );
        subtitle.getStyleClass().add("dashboard-subtitle");

        VBox heading = new VBox(5, title, subtitle);


        // Summary cards
        GridPane cards = new GridPane();
        cards.setHgap(16);
        cards.setVgap(16);

        cards.add(createCard(
                "TOTAL CREW MEMBERS",
                crewValue,
                "Registered in ASTRA"
        ), 0, 0);

        cards.add(createCard(
                "ACTIVE ALERTS",
                alertsValue,
                "Require medical review"
        ), 1, 0);

        cards.add(createCard(
                "OPEN MEDICAL CASES",
                casesValue,
                "Cases not yet closed"
        ), 2, 0);

        cards.add(createCard(
                "RECENT MEASUREMENTS",
                measurementsValue,
                "Recorded in the system"
        ), 3, 0);

        // Four equal-width columns
        for (int i = 0; i < 4; i++) {

            javafx.scene.layout.ColumnConstraints column =
                    new javafx.scene.layout.ColumnConstraints();

            column.setPercentWidth(25);
            cards.getColumnConstraints().add(column);
        }


        // Recent measurements table
        Label measurementsTitle =
                new Label("Recent Measurements");

        measurementsTitle.getStyleClass().add("section-title");

        Label measurementsSubtitle =
                new Label("Latest recorded crew health indicators");

        measurementsSubtitle.getStyleClass().add("dashboard-subtitle");

        crewColumn.setCellValueFactory(data -> {
            int crewId = data.getValue().getCrewMemberId();

            String name = crewNames.getOrDefault(
                    crewId,
                    "Crew #" + crewId
            );

            return new ReadOnlyStringWrapper(name);
        });

        TableColumn<Measurement, String> indicatorColumn =
                new TableColumn<>("Indicator");

        indicatorColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getType().name()
                                .replace('_', ' ')
                )
        );

        TableColumn<Measurement, String> valueColumn =
                new TableColumn<>("Value");

        valueColumn.setCellValueFactory(data -> {

            Measurement measurement = data.getValue();

            String value = String.format(
                    "%.2f %s",
                    measurement.getValue(),
                    measurement.getType().getUnit()
            );

            return new ReadOnlyStringWrapper(value);
        });

        TableColumn<Measurement, String> timeColumn =
                new TableColumn<>("Time");

        timeColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue()
                                .getTimestamp()
                                .format(timeFormatter)
                )
        );

        TableColumn<Measurement, String> sourceColumn =
                new TableColumn<>("Source");

        sourceColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getOrigin().name()
                )
        );

        measurementsTable.getColumns().addAll(
                crewColumn,
                indicatorColumn,
                valueColumn,
                timeColumn,
                sourceColumn
        );

        measurementsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        measurementsTable.setPlaceholder(
                new Label("No measurements available")
        );

        VBox measurementsPanel = new VBox(
                14,
                new VBox(4, measurementsTitle, measurementsSubtitle),
                measurementsTable
        );

        measurementsPanel.getStyleClass().add("dashboard-panel");

        HBox.setHgrow(measurementsPanel, Priority.ALWAYS);
        VBox.setVgrow(measurementsTable, Priority.ALWAYS);


        // Active alerts panel
        Label alertsTitle = new Label("Active Alerts");
        alertsTitle.getStyleClass().add("section-title");

        Label alertsSubtitle = new Label(
                "Alerts requiring attention"
        );
        alertsSubtitle.getStyleClass().add("dashboard-subtitle");

        alertsList.setSpacing(12);

        monitoringStatus.getStyleClass().add("status-text");

        Label statusCaption =
                new Label("ALERT MONITORING STATUS");

        statusCaption.getStyleClass().add("card-caption");

        VBox alertsPanel = new VBox(
                14,
                new VBox(4, alertsTitle, alertsSubtitle),
                new Separator(),
                alertsList,
                statusCaption,
                monitoringStatus
        );

        alertsPanel.getStyleClass().add("dashboard-panel");
        alertsPanel.setPrefWidth(310);
        alertsPanel.setMinWidth(270);
        alertsPanel.setAlignment(Pos.TOP_LEFT);

        HBox mainContent = new HBox(
                18,
                measurementsPanel,
                alertsPanel
        );

        VBox.setVgrow(mainContent, Priority.ALWAYS);

        getChildren().addAll(
                heading,
                cards,
                mainContent
        );

        // Load actual database information
        refreshData();
    }


    // Creates one summary card
    private VBox createCard(
            String captionText,
            Label value,
            String descriptionText
    ) {

        Label caption = new Label(captionText);
        caption.getStyleClass().add("card-caption");

        value.getStyleClass().add("card-value");

        Label description = new Label(descriptionText);
        description.getStyleClass().add("card-description");

        VBox card = new VBox(
                10,
                caption,
                value,
                description
        );

        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }


    // Shows the simulation control panel below the summary cards
    public void setSimulationControls(Node controls) {
        getChildren().remove(controls);
        getChildren().add(2, controls);
    }


    // Loads information from MySQL and updates Dashboard
    public void refreshData() {

        try {

            // Get all records from repositories
            List<CrewMember> crewMembers =
                    crewRepository.findAll();

            List<Alert> alerts =
                    alertRepository.findAll();

            List<Measurement> measurements =
                    measurementRepository.findAll();

            var medicalCases =
                    caseRepository.findAll();


            // Count active alerts
            List<Alert> activeAlerts = alerts.stream()
                    .filter(alert ->
                            alert.getStatus() == AlertStatus.ACTIVE
                    )
                    .toList();


            // Count open medical cases
            long openCases = medicalCases.stream()
                    .filter(medicalCase ->
                            medicalCase.getStatus().name()
                                    .equals("OPEN")
                                    || medicalCase.getStatus().name()
                                    .equals("IN_PROGRESS")
                    )
                    .count();


            // Update summary cards
            crewValue.setText(
                    String.valueOf(crewMembers.size())
            );

            alertsValue.setText(
                    String.valueOf(activeAlerts.size())
            );

            casesValue.setText(
                    String.valueOf(openCases)
            );

            measurementsValue.setText(
                    String.valueOf(measurements.size())
            );


            crewNames = crewMembers.stream()
                    .collect(Collectors.toMap(
                            CrewMember::getId,
                            CrewMember::getName,
                            (first, second) -> first
                    ));


            crewColumn.setVisible(false);
            crewColumn.setVisible(true);

            measurementsTable.getItems().setAll(
                    measurements.stream()
                            .limit(8)
                            .toList()
            );


            // Update active alerts panel
            alertsList.getChildren().clear();

            if (activeAlerts.isEmpty()) {

                Label emptyMessage =
                        new Label("No active alerts");

                emptyMessage.getStyleClass()
                        .add("alert-placeholder");

                alertsList.getChildren().add(emptyMessage);

            } else {

                activeAlerts.stream()
                        .limit(5)
                        .forEach(alert -> {

                            int crewId = alert.getCrewMemberId();

                            String crewName = crewNames.getOrDefault(
                                    crewId,
                                    "Crew #" + crewId
                            );

                            Label alertTitle = new Label(
                                    alert.getType().name()
                                            .replace('_', ' ')
                            );

                            alertTitle.getStyleClass()
                                    .add("card-caption");

                            Label alertDescription = new Label(
                                    crewName + " | "
                                            + alert.getSeverity().name()
                            );

                            alertDescription.setWrapText(true);
                            alertDescription.getStyleClass()
                                    .add("card-description");

                            VBox alertItem = new VBox(
                                    5,
                                    alertTitle,
                                    alertDescription
                            );

                            alertItem.getStyleClass()
                                    .add("alert-item");

                            alertsList.getChildren().add(alertItem);
                        });
            }

            monitoringStatus.setText("Database connected");

        } catch (SQLException e) {

            crewValue.setText("ERR");
            alertsValue.setText("ERR");
            casesValue.setText("ERR");
            measurementsValue.setText("ERR");

            alertsList.getChildren().clear();

            Label errorMessage = new Label(
                    "Unable to load database information."
            );

            errorMessage.setWrapText(true);

            alertsList.getChildren().add(errorMessage);

            monitoringStatus.setText("Database connection failed");

            e.printStackTrace();
        }
    }
}
