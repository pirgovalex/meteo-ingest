package com.weather.telemetry.dto;

import com.weather.telemetry.domain.Alert;
import com.weather.telemetry.domain.AlertType;

import java.time.Instant;

public record AlertResponse(
        Long id,
        AlertType alertType,
        String message,
        Instant triggeredAt
) {
    public static AlertResponse from(Alert alert) {
        return new AlertResponse(
                alert.getId(),
                alert.getAlertType(),
                alert.getMessage(),
                alert.getTriggeredAt()
        );
    }
}
