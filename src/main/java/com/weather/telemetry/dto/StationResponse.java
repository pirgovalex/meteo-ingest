package com.weather.telemetry.dto;

import com.weather.telemetry.domain.Station;

import java.time.Instant;

public record StationResponse(
        Long id,
        String code,
        String name,
        double latitude,
        double longitude,
        double elevationMeters,
        Instant createdAt
) {
    public static StationResponse from(Station station) {
        return new StationResponse(
                station.getId(),
                station.getCode(),
                station.getName(),
                station.getLatitude(),
                station.getLongitude(),
                station.getElevationMeters(),
                station.getCreatedAt()
        );
    }
}
