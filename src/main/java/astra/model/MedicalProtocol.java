package astra.model;

import astra.model.enums.AlertType;
import astra.model.enums.MeasurementType;
import astra.model.enums.Severity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class MedicalProtocol {
    private final int id;
    private final String title;
    private final String category;
    private final String description;
    private final AlertType relatedAlertType;
    private final Set<MeasurementType> relevantIndicators;
    private final Severity minimumSeverity;
    private final List<String> recommendedActions;
    private final String limitations;
    private final String followUpInstructions;
    private final String referenceSource;

    // here we have one constructor, because we will have ids and all information from the very beginning
    public MedicalProtocol(
            int id,
            String title,
            String category,
            String description,
            AlertType relatedAlertType,
            Set<MeasurementType> relevantIndicators,
            Severity minimumSeverity,
            List<String> recommendedActions,
            String limitations,
            String followUpInstructions,
            String referenceSource
    ) {
        if (id <= 0) {
            throw new IllegalArgumentException("id must be positive");
        }
        validateNotBlank(title, "title");
        validateNotBlank(category, "category");
        validateNotBlank(description, "description");
        if (relatedAlertType == null) {
            throw new IllegalArgumentException("relatedAlertType must not be null");
        }
        if (relevantIndicators == null || relevantIndicators.isEmpty()) {
            throw new IllegalArgumentException("relevantIndicators must not be null or empty");
        }
        if (relevantIndicators.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("relevantIndicators must not contain null elements");
        }
        if (minimumSeverity == null) {
            throw new IllegalArgumentException("minimumSeverity must not be null");
        }
        if (recommendedActions == null || recommendedActions.isEmpty()) {
            throw new IllegalArgumentException("recommendedActions must not be null or empty");
        }

        List<String> cleanedActions = new ArrayList<>(recommendedActions.size());
        for (String action : recommendedActions) {
            validateNotBlank(action, "recommendedActions item");
            cleanedActions.add(action.trim());
        }

        validateNotBlank(limitations, "limitations");
        validateNotBlank(followUpInstructions, "followUpInstructions");
        validateNotBlank(referenceSource, "referenceSource");

        this.id = id;
        this.title = title.trim();
        this.category = category.trim();
        this.description = description.trim();
        this.relatedAlertType = relatedAlertType;
        this.relevantIndicators = Set.copyOf(relevantIndicators);
        this.minimumSeverity = minimumSeverity;
        this.recommendedActions = List.copyOf(cleanedActions);
        this.limitations = limitations.trim();
        this.followUpInstructions = followUpInstructions.trim();
        this.referenceSource = referenceSource.trim();
    }

    //getters, no setters everything should be final from installation
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public AlertType getRelatedAlertType() {
        return relatedAlertType;
    }

    public Set<MeasurementType> getRelevantIndicators() {
        return relevantIndicators;
    }

    public Severity getMinimumSeverity() {
        return minimumSeverity;
    }

    public List<String> getRecommendedActions() {
        return recommendedActions;
    }

    public String getLimitations() {
        return limitations;
    }

    public String getFollowUpInstructions() {
        return followUpInstructions;
    }

    public String getReferenceSource() {
        return referenceSource;
    }

    private void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MedicalProtocol that)) {
            return false;
        }
        return id == that.id
                && Objects.equals(title, that.title)
                && Objects.equals(category, that.category)
                && Objects.equals(description, that.description)
                && relatedAlertType == that.relatedAlertType
                && Objects.equals(relevantIndicators, that.relevantIndicators)
                && minimumSeverity == that.minimumSeverity
                && Objects.equals(recommendedActions, that.recommendedActions)
                && Objects.equals(limitations, that.limitations)
                && Objects.equals(followUpInstructions, that.followUpInstructions)
                && Objects.equals(referenceSource, that.referenceSource);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                id,
                title,
                category,
                description,
                relatedAlertType,
                relevantIndicators,
                minimumSeverity,
                recommendedActions,
                limitations,
                followUpInstructions,
                referenceSource
        );
    }
}