package astra.model;

import astra.model.enums.CaseStatus;

import java.time.LocalDateTime;
import java.util.Objects;


// from here I will try new style of comments, maybe it will be easier to understand, although a little longer

/**
 * Represents a medical case created by a medical officer
 * to investigate and document a specific alert.
 *
 * Each medical case is associated with exactly one alert.
 */
public class MedicalCase {

    private final int id;
    private final int alertId;
    private final LocalDateTime createdAt;

    private CaseStatus status;
    private LocalDateTime closedAt;


    /**
     * Constructor for creating a new medical case.
     * The database assigns the ID after the case is saved.
     *
     * @param alertId ID of the alert associated with this case
     */
    public MedicalCase(int alertId) {
        this(
                0,
                alertId,
                CaseStatus.OPEN,
                LocalDateTime.now(),
                null
        );
    }


    /**
     * Constructor for restoring a medical case from the database.
     *
     * @param id database-generated case ID
     * @param alertId associated alert ID
     * @param status current case status
     * @param createdAt case creation timestamp
     * @param closedAt case closure timestamp, or null if still open
     */
    public MedicalCase(
            int id,
            int alertId,
            CaseStatus status,
            LocalDateTime createdAt,
            LocalDateTime closedAt
    ) {

        if (id < 0) {
            throw new IllegalArgumentException("Case ID cannot be negative.");
        }

        if (alertId <= 0) {
            throw new IllegalArgumentException("Alert ID must be positive.");
        }

        this.status = Objects.requireNonNull(status, "Case status cannot be null.");
        this.createdAt = Objects.requireNonNull(
                createdAt,
                "Creation timestamp cannot be null."
        );

        if (status == CaseStatus.CLOSED && closedAt == null) {
            throw new IllegalArgumentException(
                    "A closed case must have a closure timestamp."
            );
        }

        if (status != CaseStatus.CLOSED && closedAt != null) {
            throw new IllegalArgumentException(
                    "An active case cannot have a closure timestamp."
            );
        }

        this.id = id;
        this.alertId = alertId;
        this.closedAt = closedAt;
    }


    // --------------------------------------------------
    // GETTERS
    // --------------------------------------------------

    public int getId() {
        return id;
    }

    public int getAlertId() {
        return alertId;
    }

    public CaseStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }


    /**
     * Moves the case to the IN_PROGRESS state.
     * A closed case cannot be reopened through this operation.
     */
    public void markInProgress() {

        if (status == CaseStatus.CLOSED) {
            throw new IllegalStateException(
                    "A closed medical case cannot be modified."
            );
        }

        status = CaseStatus.IN_PROGRESS;
    }


    /**
     * Closes the medical case and records the closure timestamp.
     */
    public void close() {

        if (status == CaseStatus.CLOSED) {
            throw new IllegalStateException(
                    "Medical case is already closed."
            );
        }

        status = CaseStatus.CLOSED;
        closedAt = LocalDateTime.now();
    }
}
