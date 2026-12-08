package astra.analytics.processor;

import astra.analytics.model.TimeSeries;
import astra.model.Measurement;
import astra.model.enums.MeasurementType;
import astra.repository.MeasurementRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Prepares measurement data for analytics.
 */
public class TimeSeriesProcessor {

    private final MeasurementRepository measurementRepository;

    public TimeSeriesProcessor(MeasurementRepository measurementRepository) {
        this.measurementRepository = measurementRepository;
    }

    /**
     * Loads and prepares a time series for one crew member.
     */
    public TimeSeries process(
            int crewMemberId,
            MeasurementType type,
            LocalDateTime start,
            LocalDateTime end
    ) throws SQLException {

        List<Measurement> measurements =
                measurementRepository.findByCrewMemberIdAndTypeBetween(
                        crewMemberId,
                        type,
                        start,
                        end
                );

        return new TimeSeries(
                crewMemberId,
                type,
                measurements,
                start,
                end
        );
    }
}
