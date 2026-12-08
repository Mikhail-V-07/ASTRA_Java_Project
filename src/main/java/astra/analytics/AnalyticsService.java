package astra.analytics;

import astra.analytics.analyzer.*;
import astra.analytics.model.TimeSeries;
import astra.analytics.result.*;

public class AnalyticsService {

    private final StatisticsCalculator statisticsCalculator;
    private final BaselineCalculator baselineCalculator;
    private final TrendAnalyzer trendAnalyzer;
    private final DeviationAnalyzer deviationAnalyzer;
    private final PersistenceAnalyzer persistenceAnalyzer;
    private final DataQualityAnalyzer dataQualityAnalyzer;

    public AnalyticsService(AnalysisConfiguration configuration) {

        statisticsCalculator = new StatisticsCalculator();
        baselineCalculator = new BaselineCalculator(configuration);
        trendAnalyzer = new TrendAnalyzer(configuration);

        deviationAnalyzer = new DeviationAnalyzer(configuration);
        persistenceAnalyzer = new PersistenceAnalyzer(configuration);

        dataQualityAnalyzer = new DataQualityAnalyzer(configuration);
    }

    public AnalyticsResult analyze(TimeSeries timeSeries) {

        if (timeSeries == null) {
            throw new IllegalArgumentException("Time series cannot be null");
        }

        StatisticsResult statistics =
                statisticsCalculator.analyze(timeSeries);

        BaselineResult baseline =
                baselineCalculator.analyze(timeSeries);

        TrendResult trend =
                trendAnalyzer.analyze(timeSeries);

        DeviationResult deviation =
                deviationAnalyzer.analyze(timeSeries, baseline);

        PersistenceResult persistence =
                persistenceAnalyzer.analyze(timeSeries, baseline);

        DataQualityResult dataQuality =
                dataQualityAnalyzer.analyze(timeSeries);

        return new AnalyticsResult(
                timeSeries.getCrewMemberId(),
                timeSeries.getMeasurementType(),
                timeSeries.getStart(),
                timeSeries.getEnd(),
                java.time.LocalDateTime.now(),
                statistics,
                baseline,
                trend,
                deviation,
                persistence,
                dataQuality
        );
    }
}
