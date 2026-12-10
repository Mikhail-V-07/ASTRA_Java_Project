package astra.ui.controller;

import astra.ui.component.SimulationControls;
import astra.ui.component.Sidebar;
import astra.ui.component.TopBar;
import astra.ui.view.DashboardView;
import astra.ui.view.CrewMembersView;
import astra.ui.view.MeasurementsView;
import astra.ui.view.AlertsView;
import astra.ui.view.MedicalCasesView;
import astra.ui.view.MedicalProtocolsView;

import astra.model.CrewMember;
import astra.model.enums.ScenarioType;
import astra.monitoring.MeasurementService;
import astra.monitoring.MeasurementValidationException;
import astra.monitoring.MonitoringService;
import astra.repository.AlertRepository;
import astra.repository.CrewMemberRepository;
import astra.repository.MeasurementRepository;
import astra.simulation.BaselineProvider;
import astra.simulation.MeasurementGenerator;
import astra.simulation.SimulationEngine;

import java.sql.SQLException;
import java.util.List;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import javafx.util.Duration;

public class MainController {

    private final BorderPane root;
    private final StackPane contentArea;

    private final Sidebar sidebar;
    private final TopBar topBar;

    private DashboardView dashboardView;
    private AlertsView alertsView;
    private MedicalCasesView medicalCasesView;
    private MedicalProtocolsView medicalProtocolsView;

    private String currentPage = "Mission Overview";

    private final Timeline dashboardRefresh;

    private final SimulationControls simulationControls;


    public MainController() {

        root = new BorderPane();
        contentArea = new StackPane();

        // Create navigation
        sidebar = new Sidebar(
                this::showDashboard,
                this::showCrewMembers,
                this::showMeasurements,
                this::showAlerts,
                this::showMedicalCases,
                this::showProtocols
        );

        // Create top bar
        topBar = new TopBar(this::refreshCurrentPage);

        // Configure main layout
        root.setLeft(sidebar);
        root.setTop(topBar);
        root.setCenter(contentArea);

        root.getStyleClass().add("main-background");

        // Scenario controls are created once and shown on the Dashboard
        simulationControls = new SimulationControls(simulationEngine);

        // Initial page
        showDashboard();

        // Automatic Dashboard refresh every 5 seconds
        dashboardRefresh = new Timeline(
                new KeyFrame(
                        Duration.seconds(5),
                        event -> {

                            if (currentPage.equals("Mission Overview")
                                    && dashboardView != null) {

                                dashboardView.refreshData();
                                topBar.updateTime();
                            }
                        }
                )
        );

        dashboardRefresh.setCycleCount(Timeline.INDEFINITE);
        dashboardRefresh.play();
    }


    public BorderPane getView() {
        return root;
    }


    // Dashboard
    private void showDashboard() {

        currentPage = "Mission Overview";

        dashboardView = new DashboardView();
        dashboardView.setSimulationControls(simulationControls);

        contentArea.getChildren().setAll(dashboardView);

        topBar.setPageTitle(currentPage);
        sidebar.setActiveButton(sidebar.getDashboardButton());
        topBar.updateTime();

        // Start the simulation only the first time. Later visits
        // only reload the crew, so chosen scenarios are kept.
        if (simulationEngine.isStarted()) {
            updateSimulationCrew();
        } else {
            startSimulation();
        }
    }


    // Crew Members
    private void showCrewMembers() {
        CrewMembersView view = new CrewMembersView();

        contentArea.getChildren().setAll(view);

        topBar.setPageTitle("Crew Members");
        sidebar.setActiveButton(sidebar.getCrewButton());
    }


    // Measurements
    private void showMeasurements() {

        MeasurementsView view = new MeasurementsView();

        contentArea.getChildren().setAll(view);

        topBar.setPageTitle("Measurements");
        sidebar.setActiveButton(sidebar.getMeasurementsButton());
    }


    // Alerts
    private void showAlerts() {

        currentPage = "Alerts";

        alertsView = new AlertsView();

        contentArea.getChildren().setAll(alertsView);

        topBar.setPageTitle(currentPage);
        sidebar.setActiveButton(sidebar.getAlertsButton());
        topBar.updateTime();
    }


    // Medical Cases
    private void showMedicalCases() {

        currentPage = "Medical Cases";

        medicalCasesView = new MedicalCasesView();

        contentArea.getChildren().setAll(medicalCasesView);

        topBar.setPageTitle(currentPage);
        sidebar.setActiveButton(sidebar.getCasesButton());
        topBar.updateTime();
    }


    // Medical Protocols
    private void showProtocols() {
        currentPage = "Medical Protocols";

        medicalProtocolsView = new MedicalProtocolsView();
        contentArea.getChildren().setAll(medicalProtocolsView);

        topBar.setPageTitle(currentPage);
        sidebar.setActiveButton(sidebar.getProtocolsButton());
        topBar.updateTime();
    }


    // Temporary screens
    private void showPlaceholder(
            String title,
            Button activeButton) {

        currentPage = title;

        Label message = new Label(
                title + " screen will be implemented next."
        );

        message.getStyleClass().add("placeholder-text");

        StackPane placeholder = new StackPane(message);
        placeholder.setAlignment(Pos.CENTER);

        contentArea.getChildren().setAll(placeholder);

        topBar.setPageTitle(title);
        sidebar.setActiveButton(activeButton);
        topBar.updateTime();
    }


    // Refresh button
    private void refreshCurrentPage() {

        if (currentPage.equals("Mission Overview")
                && dashboardView != null) {

            dashboardView.refreshData();

        } else if (currentPage.equals("Alerts")
                && alertsView != null) {

            alertsView.refreshData();
        } else if (currentPage.equals("Medical Cases")
                && medicalCasesView != null) {

            medicalCasesView.refreshData();
        } else if (currentPage.equals("Medical Protocols")
                && medicalProtocolsView != null) {
            medicalProtocolsView.refreshData();
        }

        topBar.updateTime();
    }



    // collecting all together

    // Repositories
    private final CrewMemberRepository crewMemberRepository =
            new CrewMemberRepository();

    // Measurement processing
    private final MeasurementService measurementService =
            new MeasurementService(
                    new MeasurementRepository(),
                    new MonitoringService(new AlertRepository())
            );

    // Simulation components
    private final BaselineProvider baselineProvider =
            new BaselineProvider();

    private final MeasurementGenerator measurementGenerator =
            new MeasurementGenerator(baselineProvider);

    private final SimulationEngine simulationEngine =
            new SimulationEngine(measurementGenerator);

    // Starts automatic measurement simulation
    private void startSimulation() {

        try {

            List<CrewMember> crew =
                    crewMemberRepository.findAll();

            if (crew.isEmpty()) {

                simulationEngine.stop();
                simulationControls.setCrew(crew);

                System.out.println(
                        "ASTRA Simulation: No crew members found."
                );

                return;
            }

            // Sends generated measurements to MeasurementService
            simulationEngine.setMeasurementListener(measurement -> {

                try {

                    measurementService.record(measurement);

                    System.out.println(
                            "Generated: "
                                    + measurement.getType()
                                    + " = "
                                    + measurement.getValue()
                    );

                } catch (SQLException |
                         MeasurementValidationException |
                         IllegalArgumentException exception) {

                    System.err.println(
                            "Measurement processing failed: "
                                    + exception.getMessage()
                    );
                }
            });

            simulationEngine.start(
                    crew,
                    ScenarioType.NORMAL
            );

            simulationControls.setCrew(crew);

            System.out.println(
                    "ASTRA Simulation started for "
                            + crew.size()
                            + " crew members."
            );

        } catch (SQLException exception) {

            System.err.println(
                    "Could not load crew for simulation: "
                            + exception.getMessage()
            );
        }
    }


    // Reloads the crew list for a running simulation
    // (for example, after a new crew member was registered)
    private void updateSimulationCrew() {

        try {

            List<CrewMember> crew =
                    crewMemberRepository.findAll();

            simulationEngine.updateCrew(crew);
            simulationControls.setCrew(crew);

        } catch (SQLException exception) {

            System.err.println(
                    "Could not reload crew for simulation: "
                            + exception.getMessage()
            );
        }
    }


    // Shuts down background processes
    public void shutdown() {

        dashboardRefresh.stop();

        simulationEngine.shutdown();

        System.out.println("ASTRA Simulation stopped.");
    }
}
