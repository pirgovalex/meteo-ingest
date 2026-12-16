package com.weather.telemetry.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BatchReadingsRequest(
        @NotEmpty @Size(max = 500) List<@Valid ReadingInput> readings
) {
}
