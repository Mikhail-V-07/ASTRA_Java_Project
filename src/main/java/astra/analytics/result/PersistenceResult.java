package astra.analytics.result;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Stores persistence and recovery analysis results.
 */
public final class PersistenceResult {

    private final int currentConsecutiveDeviations;
    private final int longestDeviationStreak;
    private final int repeatedEpisodes;

    private final Duration currentDeviationDuration;

    private final LocalDateTime lastDeviationAt;
    private final LocalDateTime recoveryAt;

    private final boolean currentlyDeviating;
    private final boolean recovered;

    public PersistenceResult(
            int currentConsecutiveDeviations,
            int longestDeviationStreak,
            int repeatedEpisodes,
            Duration currentDeviationDuration,
            LocalDateTime lastDeviationAt,
            LocalDateTime recoveryAt,
            boolean currentlyDeviating,
            boolean recovered
    ) {

        if (currentConsecutiveDeviations < 0
                || longestDeviationStreak < 0
                || repeatedEpisodes < 0) {
            throw new IllegalArgumentException(
                    "Deviation counters cannot be negative."
            );
        }

        if (currentDeviationDuration == null
                || currentDeviationDuration.isNegative()) {
            throw new IllegalArgumentException(
                    "Deviation duration cannot be null or negative."
            );
        }

        if (currentlyDeviating) {

            if (currentConsecutiveDeviations == 0
                    || lastDeviationAt == null
                    || recovered
                    || recoveryAt != null) {
                throw new IllegalArgumentException(
                        "Current deviation state is inconsistent."
                );
            }

        } else {

            if (currentConsecutiveDeviations != 0
                    || !currentDeviationDuration.isZero()) {
                throw new IllegalArgumentException(
                        "Inactive deviation cannot have a current streak or duration."
                );
            }
        }

        if (recovered && recoveryAt == null) {
            throw new IllegalArgumentException(
                    "Recovery timestamp is required."
            );
        }

        if (!recovered && recoveryAt != null) {
            throw new IllegalArgumentException(
                    "Recovery timestamp cannot exist without recovery."
            );
        }

        this.currentConsecutiveDeviations =
                currentConsecutiveDeviations;
        this.longestDeviationStreak = longestDeviationStreak;
        this.repeatedEpisodes = repeatedEpisodes;
        this.currentDeviationDuration = currentDeviationDuration;
        this.lastDeviationAt = lastDeviationAt;
        this.recoveryAt = recoveryAt;
        this.currentlyDeviating = currentlyDeviating;
        this.recovered = recovered;
    }

    public int getCurrentConsecutiveDeviations() {
        return currentConsecutiveDeviations;
    }

    public int getLongestDeviationStreak() {
        return longestDeviationStreak;
    }

    public int getRepeatedEpisodes() {
        return repeatedEpisodes;
    }

    public Duration getCurrentDeviationDuration() {
        return currentDeviationDuration;
    }

    public LocalDateTime getLastDeviationAt() {
        return lastDeviationAt;
    }

    public LocalDateTime getRecoveryAt() {
        return recoveryAt;
    }

    public boolean isCurrentlyDeviating() {
        return currentlyDeviating;
    }

    public boolean isRecovered() {
        return recovered;
    }
}