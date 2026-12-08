package astra.analytics.analyzer;

import astra.analytics.model.TimeSeries;

/**
 * Common contract for all time series analysis algorithms.
 *
 * @param <T> type of the analysis result
 */
public interface TimeSeriesAnalyzer<T> {

    /**
     * Analyzes the supplied time series.
     *
     * @param timeSeries prepared measurement time series
     * @return typed analysis result
     */
    T analyze(TimeSeries timeSeries);
}
