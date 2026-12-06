package astra.model.enums;

public enum Severity
{
    // defines the severity of alert
    LOW (1),
    MEDIUM (2),
    HIGH (3),
    CRITICAL (4);

    private final int level; // so no one can change it after installation

    Severity (int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    //checks whether this level is higher or lower than the minimum acceptable
    public boolean isAtLeast (Severity minimum) {
        if (minimum == null)
        {
            // exception handling
            throw new IllegalArgumentException("minimum severity must not be null");
        }

        return this.level >= minimum.level;
    }
}
