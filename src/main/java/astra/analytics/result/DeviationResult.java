package astra.analytics.result;

/**
 * Stores deviation analysis results relative to a reference baseline.
 */
public final class DeviationResult {

    private final double currentValue;
    private final double referenceValue;
    private final double absoluteDeviation;
    private final double percentageDeviation;
    private final double zScore;
    private final boolean hasZScore;

    public DeviationResult(
            double currentValue,
            double referenceValue,
            double absoluteDeviation,
            double percentageDeviation,
            double zScore,
            boolean hasZScore
    ) {

        if (!Double.isFinite(currentValue)
                || !Double.isFinite(referenceValue)
                || !Double.isFinite(absoluteDeviation)
                || absoluteDeviation < 0) {
            throw new IllegalArgumentException(
                    "Deviation values are invalid."
            );
        }

        if (referenceValue == 0) {
            if (!Double.isNaN(percentageDeviation)) {
                throw new IllegalArgumentException(
                        "Percentage deviation must be unavailable when reference is zero."
                );
            }
        } else if (!Double.isFinite(percentageDeviation)) {
            throw new IllegalArgumentException(
                    "Percentage deviation must be finite."
            );
        }

        if (hasZScore && !Double.isFinite(zScore)) {
            throw new IllegalArgumentException(
                    "Z-score must be finite when available."
            );
        }

        if (!hasZScore && !Double.isNaN(zScore)) {
            throw new IllegalArgumentException(
                    "Unavailable Z-score must be represented by NaN."
            );
        }

        this.currentValue = currentValue;
        this.referenceValue = referenceValue;
        this.absoluteDeviation = absoluteDeviation;
        this.percentageDeviation = percentageDeviation;
        this.zScore = zScore;
        this.hasZScore = hasZScore;
    }

    public double getCurrentValue() {
        return currentValue;
    }

    public double getReferenceValue() {
        return referenceValue;
    }

    public double getAbsoluteDeviation() {
        return absoluteDeviation;
    }

    public double getPercentageDeviation() {
        return percentageDeviation;
    }

    public double getZScore() {
        return zScore;
    }

    public boolean hasZScore() {
        return hasZScore;
    }
}