
package astra;

import astra.analytics.IndicatorProfile;
import astra.analytics.Statistics;
import astra.analytics.TrendDirection;
import astra.analytics.ValueStatus;
import astra.model.enums.MeasurementType;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StatisticsTest {

    @Test
    void shouldCalculateMean() {

        List<Double> values =
                List.of(10.0, 20.0, 30.0);

        assertEquals(
                20.0,
                Statistics.calculateMean(values)
        );
    }

    @Test
    void shouldCalculateMedianForOddNumberOfValues() {

        List<Double> values =
                List.of(5.0, 1.0, 3.0);

        assertEquals(
                3.0,
                Statistics.calculateMedian(values)
        );
    }

    @Test
    void shouldCalculateMedianForEvenNumberOfValues() {

        List<Double> values =
                List.of(1.0, 2.0, 3.0, 4.0);

        assertEquals(
                2.5,
                Statistics.calculateMedian(values)
        );
    }

    @Test
    void shouldCalculateMinimumAndMaximum() {

        List<Double> values =
                List.of(8.0, 2.0, 15.0, 4.0);

        assertEquals(
                2.0,
                Statistics.calculateMin(values)
        );

        assertEquals(
                15.0,
                Statistics.calculateMax(values)
        );
    }

    @Test
    void shouldCalculatePopulationStandardDeviation() {

        List<Double> values =
                List.of(2.0, 4.0, 4.0, 4.0,
                        5.0, 5.0, 7.0, 9.0);

        assertEquals(
                2.0,
                Statistics.calculateStandardDeviation(values),
                0.0001
        );
    }

    @Test
    void shouldDetectRisingTrend() {

        List<Double> values = List.of(
                60.0, 60.0, 60.0, 60.0, 60.0,
                70.0, 70.0, 70.0, 70.0, 70.0
        );

        assertEquals(
                TrendDirection.RISING,
                Statistics.calculateTrend(values, 5.0)
        );
    }

    @Test
    void shouldDetectFallingTrend() {

        List<Double> values = List.of(
                80.0, 80.0, 80.0, 80.0, 80.0,
                60.0, 60.0, 60.0, 60.0, 60.0
        );

        assertEquals(
                TrendDirection.FALLING,
                Statistics.calculateTrend(values, 5.0)
        );
    }

    @Test
    void shouldDetectStableTrend() {

        List<Double> values = List.of(
                60.0, 61.0, 60.0, 61.0, 60.0,
                61.0, 60.0, 61.0, 60.0, 61.0
        );

        assertEquals(
                TrendDirection.STABLE,
                Statistics.calculateTrend(values, 5.0)
        );
    }

    @Test
    void shouldReturnInsufficientDataForShortTrend() {

        List<Double> values =
                List.of(60.0, 61.0, 62.0);

        assertEquals(
                TrendDirection.INSUFFICIENT_DATA,
                Statistics.calculateTrend(values, 5.0)
        );
    }

    @Test
    void shouldClassifyGlucoseValues() {

        IndicatorProfile profile =
                IndicatorProfile.forType(
                        MeasurementType.BLOOD_GLUCOSE
                );

        assertEquals(
                ValueStatus.CRITICAL_LOW,
                profile.classify(50.0)
        );

        assertEquals(
                ValueStatus.WARNING_LOW,
                profile.classify(60.0)
        );

        assertEquals(
                ValueStatus.NORMAL,
                profile.classify(100.0)
        );

        assertEquals(
                ValueStatus.WARNING_HIGH,
                profile.classify(200.0)
        );

        assertEquals(
                ValueStatus.CRITICAL_HIGH,
                profile.classify(300.0)
        );
    }

    @Test
    void shouldRejectImplausibleValues() {

        IndicatorProfile profile =
                IndicatorProfile.forType(
                        MeasurementType.HEART_RATE
                );

        assertFalse(profile.isPlausible(0.0));
        assertFalse(profile.isPlausible(300.0));
        assertFalse(profile.isPlausible(Double.NaN));
        assertFalse(profile.isPlausible(Double.POSITIVE_INFINITY));

        assertTrue(profile.isPlausible(80.0));
    }
}
