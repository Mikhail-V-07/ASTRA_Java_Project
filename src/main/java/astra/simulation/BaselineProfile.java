// class stores the individual baselines of each astranaut


package astra.simulation; // simulation package

import astra.model.enums.MeasurementType;

import java.util.EnumMap;
import java.util.Map;


public class BaselineProfile {  // To store the baseline telemetry values

    private final Map<MeasurementType, Double> values;
    // to store measurements and their baseline values


    public BaselineProfile(Map<MeasurementType, Double> values) {
        this.values = new EnumMap<>(values);
        // creates copy of map
    }

    public double getValue(MeasurementType type) {
        return values.get(type);
    }
}