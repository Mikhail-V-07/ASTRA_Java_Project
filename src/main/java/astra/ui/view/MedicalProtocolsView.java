package astra.ui.view;

import astra.model.MedicalProtocol;
import astra.protocol.ProtocolService;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MedicalProtocolsView extends BorderPane {

    private final ProtocolService protocolService = new ProtocolService();

    private final TableView<MedicalProtocol> protocolTable =
            new TableView<>();

    private final ObservableList<MedicalProtocol> protocols =
            FXCollections.observableArrayList();

    private final TextField searchField = new TextField();

    private final Label titleLabel = new Label("Select a protocol");
    private final Label categoryLabel = new Label();
    private final Label alertTypeLabel = new Label();
    private final Label severityLabel = new Label();
    private final Label indicatorsLabel = new Label();
    private final Label descriptionLabel = new Label();
    private final Label limitationsLabel = new Label();
    private final Label followUpLabel = new Label();

    private final VBox actionsBox = new VBox(8);

    public MedicalProtocolsView() {
        setPadding(new Insets(25));
        setStyle("-fx-background-color: #f4f6fa;");

        createLayout();
        configureTable();
        refreshData();
    }

    private void createLayout() {
        Label pageTitle = new Label("Medical Protocols");
        pageTitle.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172033;"
        );

        Label subtitle = new Label(
                "Reference procedures for monitoring astronaut health"
        );
        subtitle.setStyle("-fx-text-fill: #718096; -fx-font-size: 13px;");

        VBox heading = new VBox(5, pageTitle, subtitle);

        searchField.setPromptText("Search by title, category or alert type...");
        searchField.setPrefWidth(340);
        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> filterProtocols(newValue)
        );

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(event -> refreshData());

        HBox toolbar = new HBox(10, searchField, refreshButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox topSection = new VBox(18, heading, toolbar);
        topSection.setPadding(new Insets(0, 0, 20, 0));

        VBox tableSection = new VBox(10);
        Label tableTitle = new Label("Available Protocols");
        tableTitle.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #263449;"
        );

        protocolTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );
        protocolTable.setPlaceholder(
                new Label("No protocols found.")
        );

        tableSection.getChildren().addAll(tableTitle, protocolTable);
        VBox.setVgrow(protocolTable, Priority.ALWAYS);

        SplitPane splitPane = new SplitPane(tableSection, createDetailsPanel());
        splitPane.setDividerPositions(0.55);

        setTop(topSection);
        setCenter(splitPane);
    }

    private void configureTable() {
        TableColumn<MedicalProtocol, String> idColumn =
                new TableColumn<>("ID");
        idColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getId())
                )
        );
        idColumn.setMaxWidth(60);

        TableColumn<MedicalProtocol, String> titleColumn =
                new TableColumn<>("Protocol");
        titleColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getTitle())
        );

        TableColumn<MedicalProtocol, String> categoryColumn =
                new TableColumn<>("Category");
        categoryColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getCategory())
        );

        TableColumn<MedicalProtocol, String> alertColumn =
                new TableColumn<>("Alert Type");
        alertColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        formatEnum(data.getValue().getRelatedAlertType())
                )
        );

        TableColumn<MedicalProtocol, String> severityColumn =
                new TableColumn<>("Min. Severity");
        severityColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        formatEnum(data.getValue().getMinimumSeverity())
                )
        );

        protocolTable.getColumns().addAll(
                idColumn,
                titleColumn,
                categoryColumn,
                alertColumn,
                severityColumn
        );

        protocolTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, selected) -> {
                    if (selected != null) {
                        showProtocolDetails(selected);
                    }
                });
    }

    private VBox createDetailsPanel() {
        VBox details = new VBox(13);
        details.setPadding(new Insets(20));
        details.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 8;"
        );

        titleLabel.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172033;"
        );
        titleLabel.setWrapText(true);

        categoryLabel.setStyle("-fx-text-fill: #64748b;");
        alertTypeLabel.setStyle("-fx-text-fill: #334155;");
        severityLabel.setStyle("-fx-text-fill: #334155;");
        indicatorsLabel.setStyle("-fx-text-fill: #334155;");
        descriptionLabel.setWrapText(true);
        limitationsLabel.setWrapText(true);
        followUpLabel.setWrapText(true);

        Label actionsTitle = sectionTitle("Recommended Actions");
        actionsBox.setPadding(new Insets(0, 0, 5, 0));

        VBox content = new VBox(
                8,
                titleLabel,
                categoryLabel,
                new Separator(),
                sectionTitle("Protocol Information"),
                alertTypeLabel,
                severityLabel,
                indicatorsLabel,
                new Separator(),
                sectionTitle("Description"),
                descriptionLabel,
                new Separator(),
                actionsTitle,
                actionsBox,
                new Separator(),
                sectionTitle("Limitations"),
                limitationsLabel,
                new Separator(),
                sectionTitle("Follow-up Instructions"),
                followUpLabel
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");

        details.getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        return details;
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #263449;"
        );
        return label;
    }

    private void showProtocolDetails(MedicalProtocol protocol) {
        titleLabel.setText(protocol.getTitle());
        categoryLabel.setText("Category: " + protocol.getCategory());

        alertTypeLabel.setText(
                "Related alert: " +
                        formatEnum(protocol.getRelatedAlertType())
        );

        severityLabel.setText(
                "Minimum severity: " +
                        formatEnum(protocol.getMinimumSeverity())
        );

        String indicators = protocol.getRelevantIndicators()
                .stream()
                .sorted(Comparator.comparing(type -> type.name()))
                .map(type -> type.name().replace("_", " "))
                .collect(Collectors.joining(", "));

        indicatorsLabel.setText("Relevant indicators: " + indicators);
        descriptionLabel.setText(protocol.getDescription());
        limitationsLabel.setText(protocol.getLimitations());
        followUpLabel.setText(protocol.getFollowUpInstructions());

        actionsBox.getChildren().clear();

        int number = 1;
        for (String action : protocol.getRecommendedActions()) {
            Label actionLabel = new Label(number + ". " + action);
            actionLabel.setWrapText(true);
            actionLabel.setStyle("-fx-text-fill: #334155;");
            actionsBox.getChildren().add(actionLabel);
            number++;
        }

        Label sourceLabel = new Label(
                "Reference: " + protocol.getReferenceSource()
        );
        sourceLabel.setWrapText(true);
        sourceLabel.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: #94a3b8;"
        );
        actionsBox.getChildren().add(sourceLabel);
    }

    public void refreshData() {
        protocols.setAll(protocolService.getAllProtocols());
        filterProtocols(searchField.getText());

        if (!protocolTable.getItems().isEmpty()) {
            protocolTable.getSelectionModel().selectFirst();
        }
    }

    private void filterProtocols(String query) {
        String normalizedQuery = query == null
                ? ""
                : query.trim().toLowerCase();

        List<MedicalProtocol> filtered = protocols.stream()
                .filter(protocol ->
                        protocol.getTitle().toLowerCase()
                                .contains(normalizedQuery)
                                || protocol.getCategory().toLowerCase()
                                .contains(normalizedQuery)
                                || protocol.getRelatedAlertType().name().toLowerCase()
                                .contains(normalizedQuery)
                )
                .toList();

        protocolTable.setItems(
                FXCollections.observableArrayList(filtered)
        );

        if (!filtered.isEmpty()) {
            protocolTable.getSelectionModel().selectFirst();
        } else {
            clearDetails();
        }
    }

    private void clearDetails() {
        titleLabel.setText("No protocol selected");
        categoryLabel.setText("");
        alertTypeLabel.setText("");
        severityLabel.setText("");
        indicatorsLabel.setText("");
        descriptionLabel.setText("");
        limitationsLabel.setText("");
        followUpLabel.setText("");
        actionsBox.getChildren().clear();
    }

    private String formatEnum(Enum<?> value) {
        return value.name().replace("_", " ");
    }
}
