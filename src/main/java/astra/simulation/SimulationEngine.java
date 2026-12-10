package astra.simulation; // Our simulation package

import astra.model.CrewMember;
import astra.model.Measurement;
import astra.model.enums.ScenarioType;

import java.util.ArrayList;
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

        // Copy the crew and scenarios while holding the lock,
        // because the GUI thread can change them at the same time
        List<CrewMember> currentCrew;
        Map<Integer, ScenarioType> currentScenarios;

        synchronized (this) {
            if (crew == null) {
                return;
            }
            currentCrew = new ArrayList<>(crew);
            currentScenarios = new HashMap<>(scenarios);
        }

        for (CrewMember member : currentCrew) {

            ScenarioType scenario = currentScenarios.get(member.getId());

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
            setScenario(member.getId(), scenario);
        }
    }

    // Changes one astronaut's scenario
    public synchronized void setScenario(
            int crewMemberId,
            ScenarioType scenario) {

        if (scenario == null) {
            throw new IllegalArgumentException("Scenario must not be null");
        }

        if (scenarios.containsKey(crewMemberId)
                && scenarios.get(crewMemberId) != scenario) {

            scenarios.put(crewMemberId, scenario);

            // The new scenario starts from its first cycle
            generator.resetCycle(crewMemberId);
        }
    }

    // Replaces the crew list without restarting the simulation.
    // Existing astronauts keep their scenario, new astronauts get NORMAL.
    public synchronized void updateCrew(List<CrewMember> newCrew) {

        if (crew == null) {
            return;
        }

        Map<Integer, ScenarioType> newScenarios = new HashMap<>();

        for (CrewMember member : newCrew) {
            ScenarioType oldScenario = scenarios.get(member.getId());

            if (oldScenario == null) {
                newScenarios.put(member.getId(), ScenarioType.NORMAL);
            } else {
                newScenarios.put(member.getId(), oldScenario);
            }
        }

        crew = newCrew;
        scenarios.clear();
        scenarios.putAll(newScenarios);
    }

    // Returns the scenario of one astronaut, or null if not simulated
    public synchronized ScenarioType getScenario(int crewMemberId) {
        return scenarios.get(crewMemberId);
    }

    // True when the simulation has a crew (running or paused)
    public synchronized boolean isStarted() {
        return crew != null;
    }

    // True when the simulation was started but is currently paused
    public synchronized boolean isPaused() {
        return crew != null && task == null;
    }

    public synchronized long getIntervalSeconds() {
        return intervalSeconds;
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