package com.weather.telemetry.domain;

import java.time.Instant;

public record TelemetryBatchIngestedEvent(
        Long stationId,
        Instant windowStart,
        Instant windowEnd
) {
}
