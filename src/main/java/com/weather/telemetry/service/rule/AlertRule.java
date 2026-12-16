package com.weather.telemetry.service.rule;

import com.weather.telemetry.domain.Alert;
import com.weather.telemetry.domain.SensorReading;
import com.weather.telemetry.domain.Station;

import java.util.List;
import java.util.Optional;

public interface AlertRule {

    Optional<Alert> evaluate(Station station, List<SensorReading> recentReadings);
}
