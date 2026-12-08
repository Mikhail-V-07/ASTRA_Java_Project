package astra.analytics;

import astra.analytics.model.TimeSeries;
import astra.analytics.result.AnalyticsResult;
import astra.analytics.result.CrewAnalyticsResult;
import astra.model.enums.MeasurementType;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.*;

public class CrewAnalyticsService implements AutoCloseable {

    private final TimeSeriesProcessor timeSeriesProcessor;
    private final AnalyticsService analyticsService;
    private final ExecutorService executorService;

    public CrewAnalyticsService(
            TimeSeriesProcessor timeSeriesProcessor,
            AnalysisConfiguration configuration
    ) {

        this.timeSeriesProcessor = timeSeriesProcessor;
        this.analyticsService = new AnalyticsService(configuration);

        this.executorService = Executors.newFixedThreadPool(
                MeasurementType.values().length
        );
    }

    public CrewAnalyticsResult analyzeCrewMember(
            int crewMemberId,
            LocalDateTime start,
            LocalDateTime end
    ) throws SQLException {

        if (crewMemberId <= 0 || start == null || end == null
                || !start.isBefore(end)) {
            throw new IllegalArgumentException("Invalid analysis parameters");
        }

        Map<MeasurementType, Future<AnalyticsResult>> futures =
                new EnumMap<>(MeasurementType.class);

        for (MeasurementType type : MeasurementType.values()) {

            Future<AnalyticsResult> future = executorService.submit(() -> {

                TimeSeries timeSeries = timeSeriesProcessor.process(
                        crewMemberId,
                        type,
                        start,
                        end
                );

                return analyticsService.analyze(timeSeries);
            });

            futures.put(type, future);
        }

        Map<MeasurementType, AnalyticsResult> results =
                new EnumMap<>(MeasurementType.class);

        try {

            for (Map.Entry<MeasurementType, Future<AnalyticsResult>> entry
                    : futures.entrySet()) {

                results.put(
                        entry.getKey(),
                        entry.getValue().get()
                );
            }

        } catch (InterruptedException e) {

            for (Future<?> future : futures.values()) {
                future.cancel(true);
            }

            Thread.currentThread().interrupt();

            throw new SQLException(
                    "Crew analytics was interrupted",
                    e
            );

        } catch (ExecutionException e) {

            for (Future<?> future : futures.values()) {
                future.cancel(true);
            }

            Throwable cause = e.getCause();

            if (cause instanceof SQLException sqlException) {
                throw sqlException;
            }

            throw new SQLException(
                    "Failed to analyze crew measurements",
                    cause
            );
        }

        return new CrewAnalyticsResult(
                crewMemberId,
                LocalDateTime.now(),
                results
        );
    }

    @Override
    public void close() {

        executorService.shutdown();

        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
