package com.weather.telemetry.dto;

import java.time.Instant;

public record BatchIngestResponse(
        String stationCode,
        int ingestedCount,
        Instant latestRecordedAt
) {
}
