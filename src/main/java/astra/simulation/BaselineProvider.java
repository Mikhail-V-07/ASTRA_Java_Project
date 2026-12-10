package astra.simulation; // simulation package

import astra.model.enums.MeasurementType; // Measurement types
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

// Creates baseline profiles for astronauts
public class BaselineProvider {

    // Stores profiles by astronaut ID
    private final Map<Integer, BaselineProfile> profiles = new HashMap<>();

    // Gets an existing profile or creates a new one
    public BaselineProfile getProfile(int crewMemberId) {

        if (crewMemberId <= 0) {
            throw new IllegalArgumentException("Invalid astronaut ID");
        }

        if (!profiles.containsKey(crewMemberId)) {
            profiles.put(crewMemberId, createProfile(crewMemberId));
        }

        return profiles.get(crewMemberId);
    }

    // Creates baseline values
    private BaselineProfile createProfile(int id) {

        Map<MeasurementType, Double> values =
                new EnumMap<>(MeasurementType.class);

        values.put(MeasurementType.HEART_RATE, 68.0 + id % 13);
        values.put(MeasurementType.SPO2, 96.0 + id % 4);
        values.put(MeasurementType.SYSTOLIC_BP, 112.0 + id % 15);
        values.put(MeasurementType.DIASTOLIC_BP, 72.0 + id % 11);
        values.put(MeasurementType.BLOOD_GLUCOSE, 82.0 + id % 19);
        values.put(MeasurementType.BODY_TEMPERATURE, 36.3 + (id % 6) * 0.1);
        values.put(MeasurementType.SLEEP_DURATION, 7.0 + (id % 4) * 0.5);

        return new BaselineProfile(values);
    }
}