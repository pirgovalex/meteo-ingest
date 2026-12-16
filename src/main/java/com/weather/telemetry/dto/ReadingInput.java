package com.weather.telemetry.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record ReadingInput(
        @DecimalMin("-100.0") @DecimalMax("70.0") double temperatureCelsius,
        @DecimalMin("0.0") @DecimalMax("100.0") double humidityPercent,
        @Positive double pressureHpa,
        @NotNull Instant recordedAt
) {
}
