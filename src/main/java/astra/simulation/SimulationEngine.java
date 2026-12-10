package astra.simulation; // Our simulation package

import astra.model.CrewMember;
import astra.model.Measurement;
import astra.model.enums.ScenarioType;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

// Controls the simulation
public class SimulationEngine {

    private final MeasurementGenerator generator;

    private final ScheduledExecutorService executor =
            Executors.newSingleThreadScheduledExecutor();

    private final Map<Integer, ScenarioType> scenarios = new HashMap<>();

    private List<CrewMember> crew;
    private Consumer<Measurement> listener;
    private ScheduledFuture<?> task;

    private long intervalSeconds = 15;

    // Creates the simulation engine
    public SimulationEngine(MeasurementGenerator generator) {
        this.generator = generator;
    }

    // Sets the measurement listener
    public void setMeasurementListener(Consumer<Measurement> listener) {
        this.listener = listener;
    }

    // Starts the simulation
    public synchronized void start(
            List<CrewMember> crew,
            ScenarioType scenario) {

        stopTask();

        this.crew = crew;
        scenarios.clear();

        for (CrewMember member : crew) {
            scenarios.put(member.getId(), scenario);
        }

        scheduleTask();
    }

    // Generates and sends measurements
    private void runSimulation() {

        for (CrewMember member : crew) {

            ScenarioType scenario = scenarios.get(member.getId());

            List<Measurement> measurements =
                    generator.generateBatch(List.of(member), scenario);

            for (Measurement measurement : measurements) {
                if (listener != null) {
                    listener.accept(measurement);
                }
            }
        }
    }

    // I add this function to protect periodical process from errors
    private void runSimulationSafely() {

        try {
            runSimulation();

        } catch (Exception exception) {

            System.err.println(
                    "Simulation error: " + exception.getMessage()
            );

            exception.printStackTrace();
        }
    }

    // Schedules updates
    private synchronized void scheduleTask() {
        task = executor.scheduleAtFixedRate(
                this::runSimulationSafely,
                intervalSeconds,
                intervalSeconds,
                TimeUnit.SECONDS
        );
    }

    // Pauses the simulation
    public synchronized void pause() {
        stopTask();
    }

    // Resumes the simulation
    public synchronized void resume() {
        if (crew != null && (task == null || task.isCancelled())) {
            scheduleTask();
        }
    }

    // Stops the simulation
    public synchronized void stop() {
        stopTask();
        crew = null;
        scenarios.clear();
    }

    // Changes the scenario for all astronauts
    public synchronized void setScenario(ScenarioType scenario) {
        if (crew == null) {
            return;
        }

        for (CrewMember member : crew) {
            scenarios.put(member.getId(), scenario);
        }
    }

    // Changes one astronaut's scenario
    public synchronized void setScenario(
            int crewMemberId,
            ScenarioType scenario) {

        if (scenarios.containsKey(crewMemberId)) {
            scenarios.put(crewMemberId, scenario);
        }
    }

    // Changes the update interval
    public synchronized void setIntervalSeconds(long seconds) {
        if (seconds <= 0) {
            throw new IllegalArgumentException("Interval must be positive");
        }

        intervalSeconds = seconds;

        if (crew != null && task != null && !task.isCancelled()) {
            stopTask();
            scheduleTask();
        }
    }

    // Cancels the scheduled task
    private void stopTask() {
        if (task != null) {
            task.cancel(false);
            task = null;
        }
    }

    public synchronized void shutdown() {

        stopTask();

        crew = null;
        scenarios.clear();

        executor.shutdownNow();
    }
}