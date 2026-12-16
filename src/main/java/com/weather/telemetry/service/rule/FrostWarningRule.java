package com.weather.telemetry.service.rule;

import com.weather.telemetry.domain.Alert;
import com.weather.telemetry.domain.AlertType;
import com.weather.telemetry.domain.SensorReading;
import com.weather.telemetry.domain.Station;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class FrostWarningRule implements AlertRule {

    private static final double FROST_TEMP_THRESHOLD_C = 0.0;

    @Override
    public Optional<Alert> evaluate(Station station, List<SensorReading> recentReadings) {
        if (recentReadings.isEmpty()) {
            return Optional.empty();
        }
        SensorReading latest = recentReadings.getFirst();
        if (latest.getTemperatureCelsius() <= FROST_TEMP_THRESHOLD_C) {
            String message = String.format(
                    "Frost warning at station %s: %.1f C recorded",
                    station.getCode(),
                    latest.getTemperatureCelsius()
            );
            return Optional.of(new Alert(station, AlertType.FROST_WARNING, message, latest.getRecordedAt()));
        }
        return Optional.empty();
    }
}
