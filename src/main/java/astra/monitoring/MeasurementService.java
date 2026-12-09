package astra.monitoring;

import astra.analytics.IndicatorProfile;
import astra.model.Measurement;
import astra.repository.MeasurementRepository;

import java.sql.SQLException;

/**
 * Validates and saves measurements, then sends them to monitoring.
 */
public class MeasurementService {

    private final MeasurementRepository measurementRepository;
    private final MonitoringService monitoringService;

    public MeasurementService(
            MeasurementRepository measurementRepository,
            MonitoringService monitoringService
    ) {
        this.measurementRepository = measurementRepository;
        this.monitoringService = monitoringService;
    }

    public Measurement record(Measurement measurement)
            throws SQLException, MeasurementValidationException {

        IndicatorProfile profile =
                IndicatorProfile.forType(measurement.getType());

        if (!profile.isPlausible(measurement.getValue())) {

            throw new MeasurementValidationException(
                    "Invalid value for " + measurement.getType()
                            + ": " + measurement.getValue()
            );
        }

        Measurement savedMeasurement =
                measurementRepository.save(measurement);

        monitoringService.process(savedMeasurement);

        return savedMeasurement;
    }
}