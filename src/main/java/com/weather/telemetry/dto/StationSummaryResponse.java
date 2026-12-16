package com.weather.telemetry.dto;

import java.time.Instant;

public record StationSummaryResponse(
        String stationCode,
        Instant from,
        Instant to,
        long readingCount,
        Double averageTemperatureCelsius,
        Double minTemperatureCelsius,
        Double maxTemperatureCelsius
) {
}
