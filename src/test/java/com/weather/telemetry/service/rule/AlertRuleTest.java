package com.weather.telemetry.service.rule;

import com.weather.telemetry.domain.Alert;
import com.weather.telemetry.domain.AlertType;
import com.weather.telemetry.domain.SensorReading;
import com.weather.telemetry.domain.Station;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AlertRuleTest {

    private final Station station = new Station("ST-01", "Test Station", 46.5, 7.9, 1200.0);
    private final FrostWarningRule frostRule = new FrostWarningRule();
    private final RapidPressureDropRule pressureRule = new RapidPressureDropRule();

    @Test
    void frostRuleTriggersAtOrBelowZeroCelsius() {
        SensorReading freezing = new SensorReading(station, 0.0, 85.0, 1010.0, Instant.parse("2026-12-16T10:00:00Z"));

        Optional<Alert> alert = frostRule.evaluate(station, List.of(freezing));

        assertThat(alert).isPresent();
        assertThat(alert.get().getAlertType()).isEqualTo(AlertType.FROST_WARNING);
    }

    @Test
    void frostRuleDoesNotTriggerAboveZeroCelsius() {
        SensorReading warm = new SensorReading(station, 2.5, 70.0, 1015.0, Instant.parse("2026-12-16T10:00:00Z"));

        assertThat(frostRule.evaluate(station, List.of(warm))).isEmpty();
        assertThat(frostRule.evaluate(station, List.of())).isEmpty();
    }

    @Test
    void rapidPressureDropTriggersWhenDropMeetsThreshold() {
        SensorReading latest = new SensorReading(station, 3.0, 80.0, 1005.0, Instant.parse("2026-12-16T11:00:00Z"));
        SensorReading earlier = new SensorReading(station, 4.0, 75.0, 1008.5, Instant.parse("2026-12-16T10:00:00Z"));

        Optional<Alert> alert = pressureRule.evaluate(station, List.of(latest, earlier));

        assertThat(alert).isPresent();
        assertThat(alert.get().getAlertType()).isEqualTo(AlertType.RAPID_PRESSURE_DROP);
    }

    @Test
    void rapidPressureDropDoesNotTriggerForSmallDropOrSingleReading() {
        SensorReading latest = new SensorReading(station, 3.0, 80.0, 1007.0, Instant.parse("2026-12-16T11:00:00Z"));
        SensorReading earlier = new SensorReading(station, 4.0, 75.0, 1009.0, Instant.parse("2026-12-16T10:00:00Z"));

        assertThat(pressureRule.evaluate(station, List.of(latest, earlier))).isEmpty();
        assertThat(pressureRule.evaluate(station, List.of(latest))).isEmpty();
    }
}
