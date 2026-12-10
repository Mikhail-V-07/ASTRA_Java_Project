// this class uses the baseline values from baselineProvider, to generate new
// creates the objects of Measurements with the current time




package astra.simulation;

import astra.model.CrewMember;
import astra.model.Measurement;
import astra.model.enums.MeasurementType;
import astra.model.enums.ScenarioType;
import astra.model.enums.DataOrigin;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Generates astronaut measurements
public class MeasurementGenerator {

    // After this many cycles GRADUAL_DEVIATION stops growing
    // (40 cycles = 10 minutes with the default 15 second interval)
    public static final int MAX_DRIFT_CYCLES = 40;

    private final BaselineProvider baselineProvider;
    private final Map<Integer, Integer> cycles = new HashMap<>();
    private final Map<Integer, Double> sleepValues = new HashMap<>();

    // Connects the generator to the baseline provider
    public MeasurementGenerator(BaselineProvider baselineProvider) {
        this.baselineProvider = baselineProvider;
    }

    // Starts counting cycles from the beginning for one astronaut.
    // Called when the astronaut's scenario changes, so a new scenario
    // always starts from cycle 1 (for example, gradual deviation starts small).
    public synchronized void resetCycle(int crewMemberId) {
        cycles.remove(crewMemberId);
    }

    // Generates one measurement
    public synchronized Measurement generateMeasurement(
            CrewMember member,
            MeasurementType type,
            ScenarioType scenario) {

        int id = member.getId();
        int cycle = cycles.getOrDefault(id, 0) + 1;
        cycles.put(id, cycle);

        return createMeasurement(member, type, scenario, cycle);
    }

    // Generates all seven measurements for each astronaut
    public synchronized List<Measurement> generateBatch(
            List<CrewMember> crew,
            ScenarioType scenario) {

        List<Measurement> measurements = new ArrayList<>();

        for (CrewMember member : crew) {
            int id = member.getId();
            int cycle = cycles.getOrDefault(id, 0) + 1;
            cycles.put(id, cycle);

            for (MeasurementType type : MeasurementType.values()) {
                measurements.add(
                        createMeasurement(member, type, scenario, cycle)
                );
            }
        }

        return measurements;
    }

    // Creates a measurement using the astronaut's baseline
    private Measurement createMeasurement(
            CrewMember member,
            MeasurementType type,
            ScenarioType scenario,
            int cycle) {

        double baseline = baselineProvider
                .getProfile(member.getId())
                .getValue(type);

        double value = calculateValue(
                member.getId(), type, scenario, cycle, baseline
        );

        return new Measurement(
                member.getId(),
                type,
                value,
                LocalDateTime.now(),
                DataOrigin.SIMULATION
        );
    }

    // Calculates a value for the selected scenario
    private double calculateValue(
            int id,
            MeasurementType type,
            ScenarioType scenario,
            int cycle,
            double baseline) {

        double change = 0;

        if (scenario == ScenarioType.NORMAL) {
            change = Math.sin(cycle + id) * 2;
        }

        // Gradual deviation grows only during the first MAX_DRIFT_CYCLES cycles,
        // then the values stay at that level instead of drifting forever
        int driftCycle = Math.min(cycle, MAX_DRIFT_CYCLES);

        if (scenario == ScenarioType.GRADUAL_DEVIATION) {
            change = driftCycle * 0.5;
        }

        if (scenario == ScenarioType.SUDDEN_ANOMALY) {
            change = 15;
        }

        // Sleep changes less often
        if (type == MeasurementType.SLEEP_DURATION) {
            if (cycle == 1 || cycle % 4 == 0) {
                double sleepChange = scenario == ScenarioType.NORMAL ? Math.sin(cycle + id) * 0.2
                        : scenario == ScenarioType.GRADUAL_DEVIATION ? -driftCycle * 0.05 : -1;

                sleepValues.put(id, baseline + sleepChange);
            }

            return sleepValues.get(id);
        }

        double value = baseline;

        switch (type) {
            case HEART_RATE:
                value += change;
                break;

            case SPO2:
                value -= scenario == ScenarioType.NORMAL ? change * 0.2 : change * 0.1;
                break;

            case SYSTOLIC_BP:
                value += change;
                value = Math.max(value, baselineProvider.getProfile(id).getValue(MeasurementType.DIASTOLIC_BP) + 20);
                break;

            case DIASTOLIC_BP:
                value += scenario == ScenarioType.NORMAL ? change * 0.2 : change * 0.3;
                value = Math.min(value, baselineProvider.getProfile(id) .getValue(MeasurementType.SYSTOLIC_BP) - 20);
                break;

            case BLOOD_GLUCOSE:
                value += change * 0.3;
                break;

            case BODY_TEMPERATURE:
                value += change * 0.02;
                break;

            default:
                break;
        }

        return value;
    }
}