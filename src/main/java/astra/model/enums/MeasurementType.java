package astra.model.enums;

public enum MeasurementType
{
    // what is the type of our measurement
    HEART_RATE("BPM"),
    SPO2("%"),
    SYSTOLIC_BP("mmHg"),
    DIASTOLIC_BP("mmHg"),
    BLOOD_GLUCOSE("mg/dL"),
    BODY_TEMPERATURE("°C"),
    SLEEP_DURATION("hours");

    private final String unit; // so no one can change this values

    // just constructor
    MeasurementType(String unit) {
        this.unit = unit;
    }

    // getter method
    public String getUnit() {
        return unit;
    }
}
