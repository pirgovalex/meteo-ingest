package com.weather.telemetry.service.rule;

import com.weather.telemetry.domain.Alert;
import com.weather.telemetry.domain.AlertType;
import com.weather.telemetry.domain.SensorReading;
import com.weather.telemetry.domain.Station;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class RapidPressureDropRule implements AlertRule {

    private static final double PRESSURE_DROP_THRESHOLD_HPA = 3.0;

    @Override
    public Optional<Alert> evaluate(Station station, List<SensorReading> recentReadings) {
        if (recentReadings.size() < 2) {
            return Optional.empty();
        }
        SensorReading latest = recentReadings.getFirst();
        double maxRecentPressure = recentReadings.stream()
                .skip(1)
                .mapToDouble(SensorReading::getPressureHpa)
                .max()
                .orElse(latest.getPressureHpa());

        double drop = maxRecentPressure - latest.getPressureHpa();
        if (drop >= PRESSURE_DROP_THRESHOLD_HPA) {
            String message = String.format(
                    "Rapid pressure drop at station %s: %.1f hPa drop (now %.1f hPa)",
                    station.getCode(),
                    drop,
                    latest.getPressureHpa()
            );
            return Optional.of(new Alert(station, AlertType.RAPID_PRESSURE_DROP, message, latest.getRecordedAt()));
        }
        return Optional.empty();
    }
}
