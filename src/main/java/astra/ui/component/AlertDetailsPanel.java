package astra.ui.component;

import astra.analytics.AnalyticsService;
import astra.analytics.IndicatorSummary;
import astra.model.Alert;
import astra.model.MedicalProtocol;
import astra.protocol.ProtocolService;
import astra.repository.MeasurementRepository;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Side panel used on the Alerts and Medical Cases screens.
 *
 * For the selected alert it shows:
 * - recommended medical protocols (from ProtocolService)
 * - analytics of the alert's indicator for the last 24 hours (from AnalyticsService)
 */
public class AlertDetailsPanel extends ScrollPane {

    // How many hours of measurements are used for analytics
    private static final int ANALYTICS_HOURS = 24;

    private final ProtocolService protocolService = new ProtocolService();
    private final AnalyticsService analyticsService =
            new AnalyticsService(new MeasurementRepository());

    private final VBox content = new VBox(12);

    public AlertDetailsPanel() {

        content.setPadding(new Insets(18));
        content.getStyleClass().add("dashboard-panel");

        setContent(content);
        setFitToWidth(true);
        setPrefWidth(390);
        setMinWidth(320);
        getStyleClass().add("protocol-scroll");

        showMessage("Select an alert to see recommended protocols and analytics.");
    }

    // Shows a simple text instead of alert details
    public void showMessage(String message) {

        content.getChildren().clear();

        Label title = new Label("Alert Details");
        title.getStyleClass().add("section-title");

        content.getChildren().addAll(title, createText(message));
    }

    // Shows protocols and analytics for one alert
    public void showAlert(Alert alert, String crewName) {

        if (alert == null) {
            showMessage("Select an alert to see recommended protocols and analytics.");
            return;
        }

        content.getChildren().clear();

        Label title = new Label("Alert #" + alert.getId());
        title.getStyleClass().add("section-title");

        Label summary = createText(
                crewName + " | " + formatEnum(alert.getMeasurementType().name())
                        + " | " + alert.getSeverity() + " | " + alert.getStatus()
        );

        content.getChildren().addAll(title, summary, new Separator());

        addProtocolSection(alert);

        content.getChildren().add(new Separator());

        addAnalyticsSection(alert);
    }

    private void addProtocolSection(Alert alert) {

        content.getChildren().add(createCaption("RECOMMENDED PROTOCOLS"));

        List<MedicalProtocol> protocols =
                protocolService.getRecommendedProtocols(alert);

        if (protocols.isEmpty()) {
            content.getChildren().add(createText(
                    "No protocol matches this alert ("
                            + formatEnum(alert.getType().name()) + ", "
                            + alert.getSeverity() + " severity)."
            ));
            return;
        }

        for (MedicalProtocol protocol : protocols) {

            Label protocolTitle = new Label(protocol.getTitle());
            protocolTitle.getStyleClass().add("detail-heading");

            VBox protocolBox = new VBox(5);
            protocolBox.getChildren().add(protocolTitle);
            protocolBox.getChildren().add(createText(
                    protocol.getCategory() + " | minimum severity: "
                            + protocol.getMinimumSeverity()
            ));

            // Numbered list of recommended actions
            int number = 1;
            for (String action : protocol.getRecommendedActions()) {
                protocolBox.getChildren().add(createText(number + ". " + action));
                number++;
            }

            protocolBox.getChildren().add(createText(
                    "Follow-up: " + protocol.getFollowUpInstructions()
            ));
            protocolBox.getChildren().add(createText(
                    "Limitations: " + protocol.getLimitations()
            ));

            content.getChildren().add(protocolBox);
        }
    }

    private void addAnalyticsSection(Alert alert) {

        content.getChildren().add(createCaption(
                formatEnum(alert.getMeasurementType().name())
                        + " ANALYTICS - LAST " + ANALYTICS_HOURS + " HOURS"
        ));

        // One extra minute, because MySQL rounds times to whole seconds
        // and the newest measurement could otherwise be missed
        LocalDateTime to = LocalDateTime.now().plusMinutes(1);
        LocalDateTime from = LocalDateTime.now().minusHours(ANALYTICS_HOURS);

        IndicatorSummary summary;

        try {
            summary = analyticsService.summarize(
                    alert.getCrewMemberId(),
                    alert.getMeasurementType(),
                    from,
                    to
            );
        } catch (SQLException exception) {
            content.getChildren().add(createText(
                    "Could not load analytics: " + exception.getMessage()
            ));
            return;
        }

        if (summary.getMeasurementCount() == 0) {
            content.getChildren().add(createText(
                    "No measurements in the last " + ANALYTICS_HOURS + " hours."
            ));
            return;
        }

        String unit = alert.getMeasurementType().getUnit();

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(6);

        int row = 0;
        addRow(grid, row++, "Measurements", String.valueOf(summary.getMeasurementCount()));
        addRow(grid, row++, "Latest value", formatValue(summary.getLatestValue(), unit));
        addRow(grid, row++, "Change from previous", formatChange(summary.getChangeFromPrevious(), unit));
        addRow(grid, row++, "Minimum", formatValue(summary.getMinimum(), unit));
        addRow(grid, row++, "Maximum", formatValue(summary.getMaximum(), unit));
        addRow(grid, row++, "Mean", formatValue(summary.getMean(), unit));
        addRow(grid, row++, "Median", formatValue(summary.getMedian(), unit));
        addRow(grid, row++, "Standard deviation", formatValue(summary.getStandardDeviation(), unit));
        addRow(grid, row++, "Outside normal range", summary.getAbnormalCount()
                + " of " + summary.getMeasurementCount());
        addRow(grid, row, "Trend", formatEnum(summary.getTrend().name()));

        content.getChildren().add(grid);
    }

    private void addRow(GridPane grid, int row, String name, String value) {

        Label nameLabel = createCaption(name.toUpperCase());
        Label valueLabel = createText(value);

        grid.add(nameLabel, 0, row);
        grid.add(valueLabel, 1, row);
    }

    // Values can be null when there is not enough data
    private String formatValue(Double value, String unit) {
        if (value == null) {
            return "-";
        }
        return String.format("%.2f %s", value, unit);
    }

    private String formatChange(Double value, String unit) {
        if (value == null) {
            return "-";
        }
        return String.format("%+.2f %s", value, unit);
    }

    private String formatEnum(String name) {
        return name.replace('_', ' ');
    }

    private Label createCaption(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("card-caption");
        return label;
    }

    private Label createText(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("detail-text");
        label.setWrapText(true);
        return label;
    }
}
