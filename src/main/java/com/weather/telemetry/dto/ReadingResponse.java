package com.weather.telemetry.dto;

import com.weather.telemetry.domain.SensorReading;

import java.time.Instant;

public record ReadingResponse(
        Long id,
        double temperatureCelsius,
        double humidityPercent,
        double pressureHpa,
        Instant recordedAt
) {
    public static ReadingResponse from(SensorReading reading) {
        return new ReadingResponse(
                reading.getId(),
                reading.getTemperatureCelsius(),
                reading.getHumidityPercent(),
                reading.getPressureHpa(),
                reading.getRecordedAt()
        );
    }
}
