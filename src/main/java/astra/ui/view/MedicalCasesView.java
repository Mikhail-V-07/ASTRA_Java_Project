package astra.ui.view;

import astra.model.Alert;
import astra.model.CaseNote;
import astra.model.CrewMember;
import astra.model.MedicalCase;
import astra.model.enums.CaseStatus;
import astra.repository.AlertRepository;
import astra.repository.CaseNoteRepository;
import astra.repository.CrewMemberRepository;
import astra.repository.MedicalCaseRepository;
import astra.service.MedicalCaseService;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MedicalCasesView extends VBox {

    private final AlertRepository alertRepository;
    private final CrewMemberRepository crewRepository;
    private final MedicalCaseRepository caseRepository;
    private final CaseNoteRepository noteRepository;
    private final MedicalCaseService caseService;

    private final TableView<MedicalCase> table;
    private final ComboBox<Alert> alertBox;

    private final Map<Integer, Alert> alertsById = new HashMap<>();
    private final Map<Integer, String> crewNames = new HashMap<>();

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public MedicalCasesView() {

        alertRepository = new AlertRepository();
        crewRepository = new CrewMemberRepository();
        caseRepository = new MedicalCaseRepository();
        noteRepository = new CaseNoteRepository();

        caseService = new MedicalCaseService(
                alertRepository,
                caseRepository,
                noteRepository
        );

        table = new TableView<>();
        alertBox = new ComboBox<>();

        setSpacing(18);
        setPadding(new Insets(25));

        Label heading = new Label("Medical Case Management");
        heading.getStyleClass().add("section-title");

        Label description = new Label(
                "Investigate alerts, document observations and manage medical cases."
        );

        // Create case section
        Label createLabel = new Label("Create case from alert:");

        alertBox.setPrefWidth(420);
        alertBox.setPromptText("Select an alert");

        alertBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Alert alert) {
                if (alert == null) {
                    return "";
                }

                String crew = crewNames.getOrDefault(
                        alert.getCrewMemberId(),
                        "Unknown crew"
                );

                return "#" + alert.getId()
                        + " | " + crew
                        + " | " + alert.getMeasurementType()
                        + " | " + alert.getSeverity();
            }

            @Override
            public Alert fromString(String string) {
                return null;
            }
        });

        Button createButton = new Button("Create Case");
        Button refreshButton = new Button("Refresh");

        createButton.setOnAction(event -> createCase());
        refreshButton.setOnAction(event -> refreshData());

        HBox createSection = new HBox(
                10,
                createLabel,
                alertBox,
                createButton,
                refreshButton
        );

        // Case actions
        Button startButton = new Button("Start Investigation");
        Button notesButton = new Button("View Notes");
        Button addNoteButton = new Button("Add Note");
        Button closeButton = new Button("Close Case");

        startButton.setOnAction(event -> startSelectedCase());
        notesButton.setOnAction(event -> viewNotes());
        addNoteButton.setOnAction(event -> addNote());
        closeButton.setOnAction(event -> closeSelectedCase());

        HBox actionSection = new HBox(
                10,
                startButton,
                notesButton,
                addNoteButton,
                closeButton
        );

        configureTable();

        getChildren().addAll(
                heading,
                description,
                createSection,
                actionSection,
                table
        );

        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);

        refreshData();
    }

    private void configureTable() {

        TableColumn<MedicalCase, String> idColumn =
                new TableColumn<>("Case ID");

        idColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getId())
                )
        );

        TableColumn<MedicalCase, String> alertColumn =
                new TableColumn<>("Alert ID");

        alertColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getAlertId())
                )
        );

        TableColumn<MedicalCase, String> crewColumn =
                new TableColumn<>("Crew Member");

        crewColumn.setCellValueFactory(data -> {

            Alert alert = alertsById.get(
                    data.getValue().getAlertId()
            );

            if (alert == null) {
                return new ReadOnlyStringWrapper("Unknown");
            }

            return new ReadOnlyStringWrapper(
                    crewNames.getOrDefault(
                            alert.getCrewMemberId(),
                            "Unknown"
                    )
            );
        });

        TableColumn<MedicalCase, String> indicatorColumn =
                new TableColumn<>("Indicator");

        indicatorColumn.setCellValueFactory(data -> {

            Alert alert = alertsById.get(
                    data.getValue().getAlertId()
            );

            return new ReadOnlyStringWrapper(
                    alert == null
                            ? "Unknown"
                            : alert.getMeasurementType().name()
            );
        });

        TableColumn<MedicalCase, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getStatus().name()
                )
        );

        TableColumn<MedicalCase, String> createdColumn =
                new TableColumn<>("Created At");

        createdColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getCreatedAt().format(dateFormatter)
                )
        );

        TableColumn<MedicalCase, String> closedColumn =
                new TableColumn<>("Closed At");

        closedColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getClosedAt() == null
                                ? "-"
                                : data.getValue().getClosedAt()
                                .format(dateFormatter)
                )
        );

        table.getColumns().addAll(
                idColumn,
                alertColumn,
                crewColumn,
                indicatorColumn,
                statusColumn,
                createdColumn,
                closedColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );
    }

    public void refreshData() {

        try {
            crewNames.clear();
            alertsById.clear();

            List<CrewMember> crewMembers = crewRepository.findAll();

            for (CrewMember member : crewMembers) {
                crewNames.put(member.getId(), member.getName());
            }

            List<Alert> alerts = alertRepository.findAll();

            for (Alert alert : alerts) {
                alertsById.put(alert.getId(), alert);
            }

            List<MedicalCase> cases = caseService.getAllCases();

            table.setItems(
                    FXCollections.observableArrayList(cases)
            );

            // Only alerts without an existing medical case
            // can be used to create a new case.
            List<Alert> availableAlerts = alerts.stream()
                    .filter(alert -> cases.stream().noneMatch(
                            medicalCase ->
                                    medicalCase.getAlertId() == alert.getId()
                    ))
                    .toList();

            alertBox.setItems(
                    FXCollections.observableArrayList(availableAlerts)
            );

            table.refresh();

        } catch (SQLException exception) {
            showError("Could not load medical cases:\n"
                    + exception.getMessage());
        }
    }

    private void createCase() {

        Alert selectedAlert = alertBox.getValue();

        if (selectedAlert == null) {
            showWarning("Select an alert first.");
            return;
        }

        try {
            caseService.createCase(selectedAlert.getId());

            alertBox.setValue(null);
            refreshData();

            showInformation("Medical case created successfully.");

        } catch (SQLException | IllegalArgumentException |
                 IllegalStateException exception) {

            showError(exception.getMessage());
        }
    }

    private void startSelectedCase() {

        MedicalCase selected = getSelectedCase();

        if (selected == null) {
            return;
        }

        try {
            caseService.startCase(selected.getId());

            refreshData();

            showInformation("Investigation started.");

        } catch (SQLException | IllegalArgumentException |
                 IllegalStateException exception) {

            showError(exception.getMessage());
        }
    }

    private void closeSelectedCase() {

        MedicalCase selected = getSelectedCase();

        if (selected == null) {
            return;
        }

        try {
            caseService.closeCase(selected.getId());

            refreshData();

            showInformation("Medical case closed.");

        } catch (SQLException | IllegalArgumentException |
                 IllegalStateException exception) {

            showError(exception.getMessage());
        }
    }

    private void addNote() {

        MedicalCase selected = getSelectedCase();

        if (selected == null) {
            return;
        }

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Add Case Note");
        dialog.setHeaderText(
                "Medical Case #" + selected.getId()
        );
        dialog.setContentText("Enter your observation:");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty() || result.get().isBlank()) {
            return;
        }

        try {
            caseService.addNote(
                    selected.getId(),
                    result.get()
            );

            showInformation("Note added successfully.");

        } catch (SQLException | IllegalArgumentException |
                 IllegalStateException exception) {

            showError(exception.getMessage());
        }
    }

    private void viewNotes() {

        MedicalCase selected = getSelectedCase();

        if (selected == null) {
            return;
        }

        try {
            List<CaseNote> notes =
                    caseService.getNotes(selected.getId());

            StringBuilder content = new StringBuilder();

            if (notes.isEmpty()) {
                content.append("No notes have been added yet.");
            } else {
                for (CaseNote note : notes) {
                    content.append(
                            note.getCreatedAt().format(dateFormatter)
                    );

                    content.append("\n");
                    content.append(note.getNote());
                    content.append("\n\n");
                }
            }

            TextArea textArea = new TextArea(content.toString());
            textArea.setEditable(false);
            textArea.setWrapText(true);
            textArea.setPrefRowCount(12);

            javafx.scene.control.Alert dialog =
                    new javafx.scene.control.Alert(
                            javafx.scene.control.Alert.AlertType.INFORMATION
                    );

            dialog.setTitle("Medical Case Notes");
            dialog.setHeaderText(
                    "Case #" + selected.getId()
            );
            dialog.getDialogPane().setContent(textArea);
            dialog.showAndWait();

        } catch (SQLException | IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private MedicalCase getSelectedCase() {

        MedicalCase selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showWarning("Select a medical case first.");
        }

        return selected;
    }

    private void showWarning(String message) {

        javafx.scene.control.Alert dialog =
                new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.WARNING
                );

        dialog.setTitle("Warning");
        dialog.setHeaderText(null);
        dialog.setContentText(message);
        dialog.showAndWait();
    }

    private void showError(String message) {

        javafx.scene.control.Alert dialog =
                new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.ERROR
                );

        dialog.setTitle("Error");
        dialog.setHeaderText(null);
        dialog.setContentText(message);
        dialog.showAndWait();
    }

    private void showInformation(String message) {

        javafx.scene.control.Alert dialog =
                new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.INFORMATION
                );

        dialog.setTitle("ASTRA");
        dialog.setHeaderText(null);
        dialog.setContentText(message);
        dialog.showAndWait();
    }
}