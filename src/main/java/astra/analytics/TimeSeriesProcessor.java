package astra.analytics;

import astra.analytics.model.TimeSeries;
import astra.model.Measurement;
import astra.model.enums.MeasurementType;
import astra.repository.MeasurementRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class TimeSeriesProcessor {

    private final MeasurementRepository measurementRepository;

    public TimeSeriesProcessor(MeasurementRepository measurementRepository) {
        this.measurementRepository = measurementRepository;
    }

    public TimeSeries process(
            int crewMemberId,
            MeasurementType type,
            LocalDateTime start,
            LocalDateTime end
    ) throws SQLException {

        if (crewMemberId <= 0) {
            throw new IllegalArgumentException("Invalid crew member ID");
        }

        if (type == null || start == null || end == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }

        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start must be before end");
        }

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
