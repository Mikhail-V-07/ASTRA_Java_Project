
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

    private static final String BACKGROUND = "#0d1728";
    private static final String PANEL = "#17243a";
    private static final String TEXT_PRIMARY = "#f1f5f9";
    private static final String TEXT_SECONDARY = "#94a3b8";
    private static final String TEXT_NORMAL = "#cbd5e1";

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
        setPadding(new Insets(15, 18, 15, 18));
        setStyle("-fx-background-color: " + BACKGROUND + ";");

        createLayout();
        configureTable();
        refreshData();
    }

    private void createLayout() {

        // Page heading

        Label pageTitle = new Label("Medical Protocols");
        pageTitle.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT_PRIMARY + ";"
        );

        Label subtitle = new Label(
                "Reference procedures for monitoring astronaut health"
        );
        subtitle.setStyle(
                "-fx-text-fill: " + TEXT_SECONDARY + ";" +
                        "-fx-font-size: 13px;"
        );

        VBox heading = new VBox(5, pageTitle, subtitle);

        // Search field

        searchField.setPromptText(
                "Search by title, category or alert type..."
        );
        searchField.setPrefWidth(340);
        searchField.setStyle(
                "-fx-background-color: #17243a;" +
                        "-fx-text-fill: #f1f5f9;" +
                        "-fx-prompt-text-fill: #64748b;" +
                        "-fx-border-color: #293a53;" +
                        "-fx-border-radius: 6px;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-padding: 9px;"
        );

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        filterProtocols(newValue)
        );

        // Refresh button

        Button refreshButton = new Button("Refresh");
        refreshButton.getStyleClass().add("refresh-button");
        refreshButton.setOnAction(event -> refreshData());

        HBox toolbar = new HBox(10, searchField, refreshButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox topSection = new VBox(12, heading, toolbar);
        topSection.setPadding(new Insets(0, 0, 15, 0));

        // Table section

        VBox tableSection = new VBox(10);
        tableSection.setStyle(
                "-fx-background-color: " + BACKGROUND + ";"
        );

        Label tableTitle = new Label("Available Protocols");
        tableTitle.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT_PRIMARY + ";"
        );

        protocolTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );

        Label emptyLabel = new Label("No protocols found.");
        emptyLabel.setStyle(
                "-fx-text-fill: " + TEXT_SECONDARY + ";"
        );

        protocolTable.setPlaceholder(emptyLabel);
        protocolTable.getStyleClass().add("astra-table");

        tableSection.getChildren().addAll(
                tableTitle,
                protocolTable
        );

        VBox.setVgrow(protocolTable, Priority.ALWAYS);

        // Main split layout

        SplitPane splitPane = new SplitPane(
                tableSection,
                createDetailsPanel()
        );

        splitPane.setDividerPositions(0.48);
        splitPane.getStyleClass().add("protocol-split");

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
        idColumn.setMinWidth(50);

        TableColumn<MedicalProtocol, String> titleColumn =
                new TableColumn<>("Protocol");

        titleColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getTitle()
                )
        );

        TableColumn<MedicalProtocol, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getCategory()
                )
        );

        TableColumn<MedicalProtocol, String> alertColumn =
                new TableColumn<>("Alert Type");

        alertColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        formatEnum(
                                data.getValue().getRelatedAlertType()
                        )
                )
        );

        TableColumn<MedicalProtocol, String> severityColumn =
                new TableColumn<>("Min. Severity");

        severityColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        formatEnum(
                                data.getValue().getMinimumSeverity()
                        )
                )
        );

        protocolTable.getColumns().setAll(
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
        details.setPadding(new Insets(8, 0, 8, 12));
        details.setStyle(
                "-fx-background-color: " + BACKGROUND + ";"
        );

        // Protocol title

        titleLabel.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT_PRIMARY + ";"
        );

        titleLabel.setWrapText(true);

        // Information labels

        categoryLabel.setStyle(
                "-fx-text-fill: " + TEXT_SECONDARY + ";"
        );

        alertTypeLabel.setStyle(
                "-fx-text-fill: " + TEXT_NORMAL + ";"
        );

        severityLabel.setStyle(
                "-fx-text-fill: " + TEXT_NORMAL + ";"
        );

        indicatorsLabel.setStyle(
                "-fx-text-fill: " + TEXT_NORMAL + ";"
        );

        descriptionLabel.setStyle(
                "-fx-text-fill: " + TEXT_NORMAL + ";"
        );

        limitationsLabel.setStyle(
                "-fx-text-fill: " + TEXT_NORMAL + ";"
        );

        followUpLabel.setStyle(
                "-fx-text-fill: " + TEXT_NORMAL + ";"
        );

        descriptionLabel.setWrapText(true);
        limitationsLabel.setWrapText(true);
        followUpLabel.setWrapText(true);
        indicatorsLabel.setWrapText(true);

        Label actionsTitle = sectionTitle("Recommended Actions");

        actionsBox.setPadding(new Insets(0, 0, 5, 0));

        VBox content = new VBox(
                9,
                titleLabel,
                categoryLabel,
                createSeparator(),
                sectionTitle("Protocol Information"),
                alertTypeLabel,
                severityLabel,
                indicatorsLabel,
                createSeparator(),
                sectionTitle("Description"),
                descriptionLabel,
                createSeparator(),
                actionsTitle,
                actionsBox,
                createSeparator(),
                sectionTitle("Limitations"),
                limitationsLabel,
                createSeparator(),
                sectionTitle("Follow-up Instructions"),
                followUpLabel
        );

        content.setPadding(new Insets(5));
        content.setStyle(
                "-fx-background-color: " + BACKGROUND + ";"
        );

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("protocol-scroll");

        details.getChildren().add(scrollPane);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        return details;
    }

    private Separator createSeparator() {

        Separator separator = new Separator();

        separator.setStyle(
                "-fx-background-color: #293a53;"
        );

        return separator;
    }

    private Label sectionTitle(String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #e2e8f0;"
        );

        return label;
    }

    private void showProtocolDetails(MedicalProtocol protocol) {

        titleLabel.setText(protocol.getTitle());

        categoryLabel.setText(
                "Category: " + protocol.getCategory()
        );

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
                .sorted(Comparator.comparing(Enum::name))
                .map(type -> type.name().replace("_", " "))
                .collect(Collectors.joining(", "));

        indicatorsLabel.setText(
                "Relevant indicators: " + indicators
        );

        descriptionLabel.setText(protocol.getDescription());
        limitationsLabel.setText(protocol.getLimitations());
        followUpLabel.setText(protocol.getFollowUpInstructions());

        actionsBox.getChildren().clear();

        int number = 1;

        for (String action : protocol.getRecommendedActions()) {

            Label actionLabel = new Label(
                    number + ". " + action
            );

            actionLabel.setWrapText(true);
            actionLabel.setStyle(
                    "-fx-text-fill: " + TEXT_NORMAL + ";"
            );

            actionsBox.getChildren().add(actionLabel);
            number++;
        }

        Label sourceLabel = new Label(
                "Reference: " + protocol.getReferenceSource()
        );

        sourceLabel.setWrapText(true);
        sourceLabel.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: " + TEXT_SECONDARY + ";"
        );

        actionsBox.getChildren().add(sourceLabel);
    }

    public void refreshData() {

        protocols.setAll(
                protocolService.getAllProtocols()
        );

        filterProtocols(searchField.getText());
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
                                || protocol.getRelatedAlertType().name()
                                .toLowerCase()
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
